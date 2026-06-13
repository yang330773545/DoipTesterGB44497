package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * @Author: 33077
 * @Date: 2025-11-24 20:23
 * @Deprecated: UDP_VIR = 0x0001 获取车辆识别信息
 */
public class UdpVehicleIdentificationRequest extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_UDP_VIR;

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {

    }

    /**
     * 获取车辆识别信息DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, new byte[0]);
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
