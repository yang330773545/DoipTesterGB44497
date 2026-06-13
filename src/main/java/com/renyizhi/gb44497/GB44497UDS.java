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
import java.util.concurrent.TimeUnit;

/**
 * GB44497UDS部分
 */
public abstract class GB44497UDS {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    protected byte[] sourceAddress;
    protected byte[] targetAddress;
    protected byte[] vin;

    protected OutputStream tcpOutputStream;

    // 接收数据队列
    protected final BlockingQueue<byte[]> receiverDataQueue = new ArrayBlockingQueue<>(500);

    /**
     * 完成读取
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
     * 步骤一 进入、维持、扩展模式
     */
    public void enterAndMaintainExpansionMode() throws IOException, InterruptedException, DoIpException {
        byte[] expansionMode = new byte[]{(byte)0x10, (byte)0x03};
        Message expansionModeMessage = new TcpDiagnosticMessage(sourceAddress, targetAddress, expansionMode);
        tcpOutputStream.write(expansionModeMessage.getMessage());
        TcpDiagnosticMessage tcpDiagnosticMessage  = this.checkAndReceiveUDSMessage();
        logger.info("进入扩展模式成功");
    }

    /**
     * 安全服务 （部分需要） 步骤二开始之前完成
     */
    public abstract void securityCheck() throws IOException, InterruptedException, DoIpException;

    /**
     * 步骤二 数据整合  1.发送数据整合请求 2.接收数据整合响应
     */
    public void dataIntegration() {

    }

    /**
     * 步骤三 数据整合的文件获取 JSON
     */
    public abstract void integratedJSONRetrieval() throws IOException, InterruptedException, DoIpException;


    /**
     * 步骤四 解析JSON文件
     */
    public abstract void analysisJSONFile();


    /**
     * 步骤五 视频文件获取
     */
    public abstract void videoFileRetrieval();

    /**
     * 步骤六 退出扩展模式
     */
    public void exitExpansionMode() {

    }

    /**
     * 公用方法 传输并校验文件  1.请求传输 2传输 3退出传输 4.校验响应
     */
    public void transmitAndVerifyFile(String filePathAndName) throws IOException, InterruptedException, DoIpException {

        // 请求传输
        byte[] mode = new byte[]{(byte) 0x38, (byte) 0x04}; // 请求文件模式
        byte[] filePathLen = ByteUtils.intTo2ByteArray(filePathAndName.length());
        byte[] filePath = filePathAndName.getBytes();
        byte[] dataFormatIdentifier = new byte[]{(byte) 0x10}; // 高半字节 代表压缩 低半字节 代表加密
        byte[] requestFileTransfer = ByteUtils.concatenateByteArrays(mode, filePathLen, filePath, dataFormatIdentifier);
        Message requestFileTransferMessage = new TcpDiagnosticMessage(this.sourceAddress, this.targetAddress, requestFileTransfer);
        tcpOutputStream.write(requestFileTransferMessage.getMessage());
        TcpDiagnosticMessage responseFileTransfer = this.checkAndReceiveUDSMessage();
        byte[] udsFileTransfer = responseFileTransfer.getDiagnosticMessage();
        int useEndOfIndex = 3 + Byte.toUnsignedInt(udsFileTransfer[2]);
        byte[] maxNumberOfBlockLengthBytes = Arrays.copyOfRange(udsFileTransfer, 3, useEndOfIndex);
        byte[] parameterLengthBytes = Arrays.copyOfRange(udsFileTransfer, useEndOfIndex + 1, useEndOfIndex + 1 + 2);
        useEndOfIndex = useEndOfIndex + 1 + 2;
        int parameterLength = ByteUtils.byteArrayToInt(parameterLengthBytes);
        byte[] fileSizeUncompressedBytes = Arrays.copyOfRange(udsFileTransfer, useEndOfIndex, useEndOfIndex + parameterLength);
        useEndOfIndex = useEndOfIndex + parameterLength;
        byte[] fileSizeCompressedBytes = Arrays.copyOfRange(udsFileTransfer, useEndOfIndex, useEndOfIndex + parameterLength);
        logger.info("文件大小：{}", fileSizeCompressedBytes.length);

        // 传输数据
        int maxPacket = 0;
        int fileSizeCompressed = ByteUtils.byteArrayToInt(fileSizeCompressedBytes);
        int maxNumberOfBlockLength = ByteUtils.byteArrayToInt(maxNumberOfBlockLengthBytes);
        if (fileSizeCompressed % maxNumberOfBlockLength != 0) {
            maxPacket = fileSizeCompressed / maxNumberOfBlockLength + 1;
        } else {
            maxPacket = fileSizeCompressed / maxNumberOfBlockLength;
        }
        int receiveSize = 0;
        for (int i = 0; i < maxPacket; i++) {
            byte[] transferData = new byte[]{(byte) 0x36, (byte) 0x01};
            Message transferDataMessage = new TcpDiagnosticMessage(this.sourceAddress, this.targetAddress, transferData);
            tcpOutputStream.write(transferDataMessage.getMessage());
            TcpDiagnosticMessage responseTransferData = this.checkAndReceiveUDSMessage();
            byte[] udsTransferData = responseTransferData.getDiagnosticMessage();
            byte[] fileData = Arrays.copyOfRange(udsTransferData, 2, udsTransferData.length);
            receiveSize += fileData.length;
        }
        logger.info("接收文件大小：{}", receiveSize);

        // 退出传输
        byte[] exitFileTransfer = new byte[]{(byte) 0x37};
        Message exitFileTransferMessage = new TcpDiagnosticMessage(this.sourceAddress, this.targetAddress, exitFileTransfer);
        tcpOutputStream.write(exitFileTransferMessage.getMessage());
        TcpDiagnosticMessage responseExitFileTransfer = this.checkAndReceiveUDSMessage();

        // 校验文件
        byte[] verifyFile = new byte[]{(byte) 0x31, (byte) 0x01, (byte) 0xF1, (byte) 0xAB};
        Message verifyFileMessage = new TcpDiagnosticMessage(this.sourceAddress, this.targetAddress, verifyFile);
        tcpOutputStream.write(verifyFileMessage.getMessage());
        TcpDiagnosticMessage responseVerifyFile = this.checkAndReceiveUDSMessage();
    }


    public void senUDSExpansionMessage() throws DoIpException {
        Message expansionMessage = new TcpDiagnosticMessage(sourceAddress, targetAddress, new byte[]{(byte)0x10, (byte)0x03});
        expansionMessage.getMessage();
        // TODO SEND
    }


    /**
     * 检查是否肯定应答 并获取UDS数据Message
     * @return tcpDiagnosticMessage
     * @throws DoIpException 当接收超时、收到否定响应或响应格式错误时抛出
     * @throws InterruptedException
     */
    protected TcpDiagnosticMessage checkAndReceiveUDSMessage() throws DoIpException, InterruptedException {
        byte[] ackAndDiagnosticMessageBytes = receiverDataQueue.poll(1, TimeUnit.SECONDS);
        if (ackAndDiagnosticMessageBytes == null) {
            throw new DoIpException(DoIpErrorCode.UDS_RECEIVE_TIMEOUT, "等待UDS数据超时(1秒)");
        }

        try {
            byte[] ackMessageBytes = new byte[13];
            System.arraycopy(ackAndDiagnosticMessageBytes, 0, ackMessageBytes, 0, ackMessageBytes.length);
            Message ackMessage = MessageFactory.getMessage(ackMessageBytes);

            if (ackMessage instanceof TcpDiagnosticMessagePosAck) {
                byte[] diagnosticMessageBytes = new byte[ackAndDiagnosticMessageBytes.length - 13];
                System.arraycopy(ackAndDiagnosticMessageBytes, 13, diagnosticMessageBytes, 0, diagnosticMessageBytes.length);
                Message diagnosticMessage = MessageFactory.getMessage(diagnosticMessageBytes);
                if (diagnosticMessage instanceof TcpDiagnosticMessage) {
                    return (TcpDiagnosticMessage) diagnosticMessage;
                }
                throw new DoIpException(DoIpErrorCode.UDS_UNEXPECTED_MESSAGE,
                        "收到非预期的UDS诊断消息类型: " + diagnosticMessage.getClass().getSimpleName());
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
    }
}
