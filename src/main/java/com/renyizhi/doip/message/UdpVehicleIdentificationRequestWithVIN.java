package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * 带VIN的车辆识别请求报文，当VIN已知时使用
 */
public class UdpVehicleIdentificationRequestWithVIN extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_UDP_VIR_VIN.getHeaderPayloadType();

    private byte[] vin;

    public UdpVehicleIdentificationRequestWithVIN() {
    }

    public UdpVehicleIdentificationRequestWithVIN(byte[] vin) {
        if (vin == null || vin.length != 17) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.vin = vin;
    }

    @Override
    public void parsePayload(byte[] payload) {
        this.vin = payload;
    }

    @Override
    public byte[] getMessage() {
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, vin);
    }

    @Override
    public byte[] getHeaderPayloadType() {
        return this.headerPayloadType;
    }
}
