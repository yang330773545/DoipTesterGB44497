package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * @Author: 33077
 * @Date: 2025-11-25 10:39
 * @Deprecated: 诊断否定响应报文
 */
public class TcpDiagnosticMessageNegAck extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_TCP_DIAG_MESSAGE_NEG_ACK;

    // 源地址
    private byte[] sourceAddress;

    // 目标地址
    private byte[] targetAddress;

    // 诊断错误响应码 0x00~0x01保留 0x02无效源地址 0x03未知目标地址 0x04诊断消息过大 0x05内存不足 0x06无法达到目标地址 0x07网络异常 0x08传输协议错误  0x09~0xFF保留
    private byte nAckCode;

    // 响应数据
    private byte[] diagnosticMessageData;

    public TcpDiagnosticMessageNegAck() {
    }

    public TcpDiagnosticMessageNegAck(byte[] sourceAddress, byte[] targetAddress, byte nAckCode, byte[] diagnosticMessageData) {
        this.sourceAddress = sourceAddress;
        this.targetAddress = targetAddress;
        this.nAckCode = nAckCode;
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
        this.nAckCode = payload[4];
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
        netPayload[4] = nAckCode;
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
