package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * 诊断电源模式请求报文
 */
public class UdpDiagnosticPowerModeRequest extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_UDP_DIAG_POWER_MODE_REQ.getHeaderPayloadType();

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
