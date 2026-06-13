package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * @Author: 33077
 * @Date: 2025-11-25 10:38
 * @Deprecated: 诊断肯定响应报文
 */
public class TcpDiagnosticMessagePosAck extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_TCP_DIAG_MESSAGE_POS_ACK;

    // 源地址
    private byte[] sourceAddress;

    // 目标地址
    private byte[] targetAddress;

    // 诊断响应码 0x00路由确认应答（ACK）消息，表示诊断消息已被正确接收、处理并放入目标网络的传输缓冲区 0x01~0xFF保留
    private byte ackCode;

    // 诊断响应数据
    private byte[] diagnosticMessageData;

    public TcpDiagnosticMessagePosAck() {
    }

    public TcpDiagnosticMessagePosAck(byte[] sourceAddress, byte[] targetAddress, byte ackCode, byte[] diagnosticMessageData) {
        if (sourceAddress == null || sourceAddress.length != 2 || targetAddress == null || targetAddress.length != 2) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.sourceAddress = sourceAddress;
        this.targetAddress = targetAddress;
        this.ackCode = ackCode;
        this.diagnosticMessageData = diagnosticMessageData;
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.sourceAddress = Arrays.copyOfRange(payload, 0, 2);
        this.targetAddress = Arrays.copyOfRange(payload, 2, 4);
        this.ackCode = payload[4];
        this.diagnosticMessageData = Arrays.copyOfRange(payload, 5, payload.length);
    }

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        int length = sourceAddress.length + targetAddress.length + 1 + diagnosticMessageData.length;
        byte[] netPayload = new byte[length];
        System.arraycopy(sourceAddress, 0, netPayload, 0, sourceAddress.length);
        System.arraycopy(targetAddress, 0, netPayload, 2, targetAddress.length);
        netPayload[4] = ackCode;
        System.arraycopy(diagnosticMessageData, 0, netPayload, 5, diagnosticMessageData.length);
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, netPayload);
    }

    /**
     * 获取DOIP协议报头PayloadType
     *
     * @return
     */
    @Override
    public byte[] getHeaderPayloadType() {
        return this.headerPayloadType;
    }
}
