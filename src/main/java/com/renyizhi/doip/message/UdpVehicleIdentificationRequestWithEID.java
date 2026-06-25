package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * 带EID的车辆识别请求报文，当EID已知时使用
 */
public class UdpVehicleIdentificationRequestWithEID extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_UDP_VIR_EID.getHeaderPayloadType();

    private byte[] eid;

    public UdpVehicleIdentificationRequestWithEID() {
    }

    public UdpVehicleIdentificationRequestWithEID(byte[] eid) {
        if (eid == null || eid.length != 6) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.eid = eid;
    }

    @Override
    public void parsePayload(byte[] payload) {
        this.eid = payload;
    }

    @Override
    public byte[] getMessage() {
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, eid);
    }

    @Override
    public byte[] getHeaderPayloadType() {
        return this.headerPayloadType;
    }
}
