package com.renyizhi.gb44497;

import com.renyizhi.common.ByteUtils;
import com.renyizhi.common.exception.DoIpException;
import com.renyizhi.doip.message.Message;
import com.renyizhi.doip.message.TcpDiagnosticMessage;

import java.io.IOException;
import java.util.Arrays;

/**
 * 都万GB44497UDS
 */
public class DuvonnGB44497UDS extends GB44497UDS {

    /**
     * 安全服务 （部分需要） 步骤二开始之前完成
     */
    @Override
    public void securityCheck() throws IOException, InterruptedException, DoIpException {
        // 1.请求种子
        byte[] requestSeed = new byte[]{(byte) 0x27, (byte) 0x01};
        Message expansionModeMessage = new TcpDiagnosticMessage(super.sourceAddress, super.targetAddress, requestSeed);
        tcpOutputStream.write(expansionModeMessage.getMessage());
        TcpDiagnosticMessage tcpDiagnosticMessage = super.checkAndReceiveUDSMessage();
        byte[] udsMessageBytes = tcpDiagnosticMessage.getDiagnosticMessage();
        byte[] seed = new byte[udsMessageBytes.length - 2];
        System.arraycopy(udsMessageBytes, 2, seed, 0, udsMessageBytes.length - 2);
        // 计算密钥
        byte[] key = new byte[129];

        // 2.发送密钥
        byte[] sendKey = new byte[]{(byte) 0x27, (byte) 0x02};

    }

    /**
     * 步骤三 数据整合的文件获取 JSON
     */
    @Override
    public void integratedJSONRetrieval() throws IOException, InterruptedException, DoIpException {

        // 类型1 时间段整合 F1 AA + 时间
        // 类型2 时间段事件数据整合 F1 AC + 事件编号
        byte[] requestIntegratedJSON = new byte[]{(byte) 0x31, (byte) 0x01, (byte) 0xF1, (byte) 0xAA,
                (byte) 0x20, (byte) 0x25, (byte) 0x01, (byte) 0x01, (byte) 0x20, (byte) 0x25, (byte) 0x01, (byte) 0x01};
        Message expansionModeMessage = new TcpDiagnosticMessage(super.sourceAddress, super.targetAddress, requestIntegratedJSON);
        tcpOutputStream.write(expansionModeMessage.getMessage());
        TcpDiagnosticMessage tcpDiagnosticMessage = super.checkAndReceiveUDSMessage();

        String fileName = ByteUtils.byteArrayToAsciiString(vin) + "_" + "CN-DSSAD_TimeStamp_TypeII.JSON";

        // 请求传输
        byte[] mode = new byte[]{(byte) 0x38, (byte) 0x04}; // 请求文件模式
        byte[] filePathLen = ByteUtils.intTo2ByteArray(fileName.length());
        byte[] filePath = fileName.getBytes();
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
        byte[] verifyFile = new byte[]{(byte) 0x31, (byte) 0x03, (byte) 0xF1, (byte) 0xAB};
        Message verifyFileMessage = new TcpDiagnosticMessage(this.sourceAddress, this.targetAddress, verifyFile);
        tcpOutputStream.write(verifyFileMessage.getMessage());
        TcpDiagnosticMessage responseVerifyFile = this.checkAndReceiveUDSMessage();
    }

    /**
     * 步骤四 解析JSON文件
     */
    @Override
    public void analysisJSONFile() {

    }

    /**
     * 步骤五 视频文件获取
     */
    @Override
    public void videoFileRetrieval() {

    }

}
