package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * @Author: 33077
 * @Date: 2025-11-25 08:55
 * @Deprecated: TYPE_UDP_VIR_EID = 0x0002 获取车辆识别信息 有数据6字节EID 当EID已知时使用
 */
public class UdpVehicleIdentificationRequestWithEID extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_UDP_VIR_EID;

    private byte[] eid;

    public UdpVehicleIdentificationRequestWithEID() {
    }

    public UdpVehicleIdentificationRequestWithEID(byte[] eid) {
        if (eid == null || eid.length != 6) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.eid = eid;
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.eid = payload;
    }

    /**
     * 获取车辆识别信息DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, eid);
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
