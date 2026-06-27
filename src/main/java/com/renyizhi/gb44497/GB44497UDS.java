package com.renyizhi.gb44497;

import com.renyizhi.common.ByteUtils;
import com.renyizhi.common.exception.DoIpErrorCode;
import com.renyizhi.common.exception.DoIpException;
import com.renyizhi.doip.message.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * GB44497 UDS处理基类 (模板方法模式)
 *
 * 子类必须实现: securityCheck, integratedJSONRetrieval, analysisJSONFile, videoFileRetrieval
 */
public abstract class GB44497UDS {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    protected byte[] sourceAddress; // 源地址
    protected byte[] targetAddress; // 目标地址
    protected byte[] vin;   // 车架号
    protected int dataIntegrationType; // 数据整合类型 UDS 31 服务 0时间戳事件数据整合 1时间段事件数据整合

    protected OutputStream tcpOutputStream; // TCP输出流 用来接收

    private static final int RECEIVER_QUEUE_CAPACITY = 500; // 接收队列容量
    private static final int RECEIVE_TIMEOUT_SECONDS = 1; // 接收超时时间
    private static final int DOIP_HEADER_SIZE = 8; // DOIP报文头长度
    private static final int TCP_DIAG_ACK_HEADER_SIZE = DOIP_HEADER_SIZE + 5; // DOIP Diagnostic message ACK 长度
    private static final int EXPANSION_MODE_KEEPALIVE_INTERVAL_MS = 2000; // 保活间隔 UDS 10 03

    private final BlockingQueue<byte[]> receiverDataQueue = new ArrayBlockingQueue<>(RECEIVER_QUEUE_CAPACITY); // 接收队列
    private ScheduledExecutorService keepAliveExecutor; // 保活执行器
    private ScheduledFuture<?> keepAliveFuture; // 保活任务
    private volatile boolean mainFlowBusy = false; // 主流程是否繁忙 避免处理过程中保活数据干扰

    /**
     * 模板方法: 按顺序执行完整的UDS流程
     */
    public final void extractionComplete(byte[] sourceAddress, byte[] targetAddress, byte[] vin, OutputStream tcpOutputStream) throws IOException, InterruptedException, DoIpException {
        this.sourceAddress = sourceAddress;
        this.targetAddress = targetAddress;
        this.vin = vin;
        this.tcpOutputStream = tcpOutputStream;
        this.enterAndMaintainExpansionMode();
        this.securityCheck();
        this.dataIntegration();
        this.integratedJSONRetrieval();
        this.analysisJSONFile();
        this.videoFileRetrieval();
        this.exitExpansionMode();
    }

    /**
     * 步骤一: 进入扩展诊断模式 (10 03)
     */
    public void enterAndMaintainExpansionMode() throws IOException, InterruptedException, DoIpException {
        byte[] expansionMode = new byte[]{(byte) 0x10, (byte) 0x03};
        sendUdsMessage(expansionMode);
        checkAndReceiveUDSMessage();
        logger.info("进入扩展模式成功");
        startKeepAlive();
    }

    /**
     * 步骤二: 安全认证
     */
    public abstract void securityCheck() throws IOException, InterruptedException, DoIpException;

    /**
     * 步骤三: 数据整合
     */
    public void dataIntegration() throws IOException, DoIpException, InterruptedException {
        byte[] requestIntegratedJSON = null;
        if (dataIntegrationType == 0) {
            requestIntegratedJSON = new byte[]{
                    (byte) 0x31, (byte) 0x01, (byte) 0xF1, (byte) 0xAA,
                    (byte) 0x20, (byte) 0x25, (byte) 0x01, (byte) 0x01,
                    (byte) 0x20, (byte) 0x25, (byte) 0x01, (byte) 0x01
            };
        } else if (dataIntegrationType == 1) {
            requestIntegratedJSON = new byte[]{
                (byte) 0x31, (byte) 0x01, (byte) 0xF1, (byte) 0xAC,
                (byte) 0x01
            };
        }
        sendUdsMessage(requestIntegratedJSON);
        checkAndReceiveUDSMessage();
    }

    /**
     * 步骤四: 获取整合后的JSON文件
     */
    public abstract void integratedJSONRetrieval() throws IOException, InterruptedException, DoIpException;

    /**
     * 步骤五: 解析JSON文件
     */
    public abstract void analysisJSONFile();

    /**
     * 步骤六: 获取视频文件
     */
    public abstract void videoFileRetrieval();

    /**
     * 步骤七: 退出扩展诊断模式
     */
    public void exitExpansionMode() {
        stopKeepAlive();
    }

    /**
     * 发送UDS诊断消息 (synchronized防止保活线程与主线程并发写入)
     */
    protected synchronized void sendUdsMessage(byte[] udsData) throws IOException {
        Message message = new TcpDiagnosticMessage(this.sourceAddress, this.targetAddress, udsData);
        tcpOutputStream.write(message.getMessage());
    }

    /**
     * 传输并校验文件 (请求传输 -> 传输数据 -> 退出传输 -> 校验)
     *
     * @param filePathAndName 文件路径
     */
    protected void transmitAndVerifyFile(String filePathAndName) throws IOException, InterruptedException, DoIpException {
        int fileSizeCompressed = requestFileTransfer(filePathAndName);
        transferFileData(fileSizeCompressed);
        exitFileTransfer();
        verifyFile();
    }

    /**
     * 请求文件传输 (0x38)
     */
    private int requestFileTransfer(String filePathAndName) throws IOException, InterruptedException, DoIpException {
        byte[] mode = new byte[]{(byte) 0x38, (byte) 0x04};
        byte[] filePathLen = ByteUtils.intTo2ByteArray(filePathAndName.length());
        byte[] filePath = filePathAndName.getBytes();
        byte[] dataFormatIdentifier = new byte[]{(byte) 0x10};
        byte[] requestFileTransfer = ByteUtils.concatenateByteArrays(mode, filePathLen, filePath, dataFormatIdentifier);

        sendUdsMessage(requestFileTransfer);
        TcpDiagnosticMessage response = checkAndReceiveUDSMessage();
        byte[] udsData = response.getDiagnosticMessage();

        int offset = 3 + Byte.toUnsignedInt(udsData[2]);
        byte[] maxNumberOfBlockLengthBytes = Arrays.copyOfRange(udsData, 3, offset);

        byte[] parameterLengthBytes = Arrays.copyOfRange(udsData, offset + 1, offset + 3);
        offset += 3;
        int parameterLength = ByteUtils.byteArrayToInt(parameterLengthBytes);

        byte[] fileSizeUncompressedBytes = Arrays.copyOfRange(udsData, offset, offset + parameterLength);
        offset += parameterLength;
        byte[] fileSizeCompressedBytes = Arrays.copyOfRange(udsData, offset, offset + parameterLength);

        int maxNumberOfBlockLength = ByteUtils.byteArrayToInt(maxNumberOfBlockLengthBytes);
        int fileSizeCompressed = ByteUtils.byteArrayToInt(fileSizeCompressedBytes);
        logger.info("文件传输请求成功, 压缩大小: {} bytes, 最大块大小: {} bytes", fileSizeCompressed, maxNumberOfBlockLength);
        return fileSizeCompressed;
    }

    /**
     * 循环传输文件数据 (0x36)
     */
    private void transferFileData(int fileSizeCompressed) throws IOException, InterruptedException, DoIpException {
        int receiveSize = 0;
        // TODO: 根据maxNumberOfBlockLength计算实际分包数
        int maxPacket = fileSizeCompressed / 1024 + (fileSizeCompressed % 1024 != 0 ? 1 : 0);
        for (int i = 0; i < maxPacket; i++) {
            byte[] transferData = new byte[]{(byte) 0x36, (byte) 0x01};
            sendUdsMessage(transferData);
            TcpDiagnosticMessage response = checkAndReceiveUDSMessage();
            byte[] udsData = response.getDiagnosticMessage();
            byte[] fileData = Arrays.copyOfRange(udsData, 2, udsData.length);
            receiveSize += fileData.length;
        }
        logger.info("文件数据传输完成, 接收大小: {} bytes", receiveSize);
    }

    /**
     * 退出文件传输 (0x37)
     */
    private void exitFileTransfer() throws IOException, InterruptedException, DoIpException {
        sendUdsMessage(new byte[]{(byte) 0x37});
        checkAndReceiveUDSMessage();
        logger.info("文件传输退出完成");
    }

    /**
     * 校验文件 (0x31 01 F1 AB)
     */
    private void verifyFile() throws IOException, InterruptedException, DoIpException {
        sendUdsMessage(new byte[]{(byte) 0x31, (byte) 0x01, (byte) 0xF1, (byte) 0xAB});
        checkAndReceiveUDSMessage();
        logger.info("文件校验完成");
    }

    /**
     * 接收UDS数据  数据分为两段 一段为Diagnostic message ACK 一段为 Diagnostic message Reply
     */
    protected TcpDiagnosticMessage checkAndReceiveUDSMessage() throws DoIpException, InterruptedException {
        mainFlowBusy = true;
        try {
            byte[] rawBytes = receiverDataQueue.poll(RECEIVE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (rawBytes == null) {
                throw new DoIpException(DoIpErrorCode.UDS_RECEIVE_TIMEOUT, "等待UDS数据超时(1秒)");
            }

            try {
                byte[] ackBytes = new byte[TCP_DIAG_ACK_HEADER_SIZE];
                System.arraycopy(rawBytes, 0, ackBytes, 0, ackBytes.length);
                Message ackMessage = MessageFactory.getMessage(ackBytes);

                if (ackMessage instanceof TcpDiagnosticMessagePosAck) {
                    byte[] diagBytes = new byte[rawBytes.length - TCP_DIAG_ACK_HEADER_SIZE];
                    System.arraycopy(rawBytes, TCP_DIAG_ACK_HEADER_SIZE, diagBytes, 0, diagBytes.length);
                    Message diagMessage = MessageFactory.getMessage(diagBytes);
                    if (diagMessage instanceof TcpDiagnosticMessage) {
                        return (TcpDiagnosticMessage) diagMessage;
                    }
                    throw new DoIpException(DoIpErrorCode.UDS_UNEXPECTED_MESSAGE,
                            "收到非预期的UDS诊断消息类型: " + diagMessage.getClass().getSimpleName());
                } else if (ackMessage instanceof TcpDiagnosticMessageNegAck) {
                    throw new DoIpException(DoIpErrorCode.UDS_NEGATIVE_RESPONSE, "收到UDS否定响应(DoIP层)");
                } else if (ackMessage instanceof HeaderNegAck) {
                    throw new DoIpException(DoIpErrorCode.HEADER_FORMAT_ERROR, "收到DoIP头部否定响应");
                } else {
                    throw new DoIpException(DoIpErrorCode.UDS_UNEXPECTED_MESSAGE,
                            "收到非预期的消息类型: " + ackMessage.getClass().getSimpleName());
                }
            } catch (DoIpException e) {
                throw e;
            } catch (Exception e) {
                throw new DoIpException(DoIpErrorCode.UDS_UNEXPECTED_MESSAGE, "解析UDS响应数据失败", e);
            }
        } finally {
            mainFlowBusy = false;
        }
    }

    /**
     * 获取接收队列 (仅供GB44497使用)
     */
    BlockingQueue<byte[]> getReceiverDataQueue() {
        return receiverDataQueue;
    }

    /**
     * 启动扩展诊断模式保活定时器
     */
    private void startKeepAlive() {
        stopKeepAlive();
        keepAliveExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "expansion-mode-keepalive");
            t.setDaemon(true);
            return t;
        });
        keepAliveFuture = keepAliveExecutor.scheduleAtFixedRate(() -> {
            try {
                byte[] keepAliveMsg = new byte[]{(byte) 0x10, (byte) 0x03};
                synchronized (GB44497UDS.this) {
                    sendUdsMessage(keepAliveMsg);
                }
                drainKeepAliveResponse();
                logger.debug("扩展模式保活: 发送10 03并处理回复");
            } catch (Exception e) {
                logger.warn("扩展模式保活发送或接收失败", e);
            }
        }, EXPANSION_MODE_KEEPALIVE_INTERVAL_MS, EXPANSION_MODE_KEEPALIVE_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    /**
     * 停止扩展诊断模式保活定时器
     */
    private void stopKeepAlive() {
        if (keepAliveFuture != null) {
            keepAliveFuture.cancel(false);
            keepAliveFuture = null;
        }
        if (keepAliveExecutor != null) {
            keepAliveExecutor.shutdownNow();
            keepAliveExecutor = null;
        }
    }

    /**
     * 非阻塞消费保活回复，避免堆积在队列中干扰主流程
     * 主流程占用期间不消费，避免误读主流程的响应
     */
    private void drainKeepAliveResponse() {
        if (mainFlowBusy) {
            return;
        }
        byte[] rawBytes = receiverDataQueue.poll();
        if (rawBytes != null) {
            try {
                if (rawBytes.length >= TCP_DIAG_ACK_HEADER_SIZE) {
                    byte[] ackBytes = new byte[TCP_DIAG_ACK_HEADER_SIZE];
                    System.arraycopy(rawBytes, 0, ackBytes, 0, TCP_DIAG_ACK_HEADER_SIZE);
                    Message ackMessage = MessageFactory.getMessage(ackBytes);
                    if (ackMessage instanceof TcpDiagnosticMessagePosAck) {
                        logger.debug("保活回复已消费: PosAck + UDS响应");
                    } else {
                        logger.warn("保活收到非预期回复: {}", ackMessage.getClass().getSimpleName());
                    }
                }
            } catch (Exception e) {
                logger.debug("保活回复解析异常(已忽略): {}", e.getMessage());
            }
        }
    }
}
