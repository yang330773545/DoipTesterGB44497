package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * @Author: 33077
 * @Date: 2025-11-25 08:55
 * @Deprecated: TYPE_UDP_VIR_VIN = 0x0003 获取车辆识别信息 有数据17字节VIN 当VIN已知时使用
 */
public class UdpVehicleIdentificationRequestWithVIN extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_UDP_VIR_VIN;

    private byte[] vin;

    public UdpVehicleIdentificationRequestWithVIN() {
    }

    public UdpVehicleIdentificationRequestWithVIN(byte[] vin) {
        if (vin == null || vin.length != 17) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.vin = vin;
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.vin = payload;
    }

    /**
     * 获取车辆识别信息DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, vin);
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
