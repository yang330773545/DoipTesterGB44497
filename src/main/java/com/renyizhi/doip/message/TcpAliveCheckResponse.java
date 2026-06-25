package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * 诊断仪在线检查响应报文
 */
public class TcpAliveCheckResponse extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_TCP_ALIVE_RES.getHeaderPayloadType();

    private byte[] sourceAddress;

    public TcpAliveCheckResponse() {
    }

    public TcpAliveCheckResponse(byte[] sourceAddress) {
        if (sourceAddress == null || sourceAddress.length != 2) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.sourceAddress = sourceAddress;
    }

    @Override
    public void parsePayload(byte[] payload) {
        this.sourceAddress = payload;
    }

    @Override
    public byte[] getMessage() {
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, sourceAddress);
    }

    @Override
    public byte[] getHeaderPayloadType() {
        return this.headerPayloadType;
    }

    public byte[] getSourceAddress() {
        return sourceAddress;
    }
}
