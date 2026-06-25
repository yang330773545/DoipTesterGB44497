package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * 诊断仪在线检查报文，用于DoIP节点检查诊断设备是否还处于连接状态
 */
public class TcpAliveCheckRequest extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_TCP_ALIVE_REQ.getHeaderPayloadType();

    @Override
    public void parsePayload(byte[] payload) {
    }

    @Override
    public byte[] getMessage() {
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, new byte[0]);
    }

    @Override
    public byte[] getHeaderPayloadType() {
        return this.headerPayloadType;
    }
}
