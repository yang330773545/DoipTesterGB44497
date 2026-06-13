package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * @Author: 33077
 * @Date: 2025-11-25 09:50
 * @Deprecated: TYPE_TCP_ROUTING_RES = 0x0006 TCP路由激活返回
 * 源端口为TCP_DATA，目的端口为诊断设备动态定义的端口
 */
public class TCPRoutingActivationResponse extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_TCP_ROUTING_RES;

    // 诊断设备逻辑地址
    private byte[] testerAddress;

    // DoIP节点逻辑地址
    private byte[] entityAddress;

    // 路由激活响应码 0x10路由已激活 0x11路由将被激活，需要确认。
    private byte responseCode;

    // 保留字段
    private byte[] reservedForFutureUse;

    // OEM保留字段 非强制
    private byte[] oemSpecific;

    public TCPRoutingActivationResponse(){
    }

    public TCPRoutingActivationResponse(byte[] testerAddress, byte[] entityAddress, byte responseCode, byte[] reservedForFutureUse, byte[] oemSpecific) {
        if (testerAddress == null || testerAddress.length != 2 || entityAddress == null || entityAddress.length != 2 || reservedForFutureUse == null || reservedForFutureUse.length != 4) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.testerAddress = testerAddress;
        this.entityAddress = entityAddress;
        this.responseCode = responseCode;
        this.reservedForFutureUse = reservedForFutureUse;
        this.oemSpecific = oemSpecific;
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.testerAddress = Arrays.copyOfRange(payload, 0, 2);
        this.entityAddress = Arrays.copyOfRange(payload, 2, 4);
        this.responseCode = payload[4];
        this.reservedForFutureUse = Arrays.copyOfRange(payload, 5, 9);
        this.oemSpecific = Arrays.copyOfRange(payload, 9, payload.length);
    }

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        int length = testerAddress.length + entityAddress.length + 1 + reservedForFutureUse.length + oemSpecific.length;
        byte[] netPayload = new byte[length];
        System.arraycopy(testerAddress, 0, netPayload, 0, testerAddress.length);
        System.arraycopy(entityAddress, 0, netPayload, 2, entityAddress.length);
        netPayload[4] = responseCode;
        System.arraycopy(reservedForFutureUse, 0, netPayload, 5, reservedForFutureUse.length);
        System.arraycopy(oemSpecific, 0, netPayload, 9, oemSpecific.length);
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

    public byte[] getTesterAddress() {
        return testerAddress;
    }

    public byte[] getEntityAddress() {
        return entityAddress;
    }

    public byte getResponseCode() {
        return responseCode;
    }

    public byte[] getReservedForFutureUse() {
        return reservedForFutureUse;
    }

    public byte[] getOemSpecific() {
        return oemSpecific;
    }
}
