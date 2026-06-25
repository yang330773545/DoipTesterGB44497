package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * 车辆识别请求报文
 */
public class UdpVehicleIdentificationRequest extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_UDP_VIR.getHeaderPayloadType();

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
