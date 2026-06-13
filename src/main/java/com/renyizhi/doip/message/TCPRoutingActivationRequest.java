package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * @Author: 33077
 * @Date: 2025-11-25 09:33
 * @Deprecated: TYPE_TCP_ROUTING_REQ = 0x0005 获取TCP路由激活请求
 * 在车辆发现阶段结束后，外部诊断设备已确定对哪个DoIP节点进行诊断，也获取了必要的信息，这时就需要发送路由激活请求报文，在诊断设备和被诊断的DoIP节点间建立起TCP连接，以便于发送诊断数据
 */
public class TCPRoutingActivationRequest extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_TCP_ROUTING_REQ;

    // 外部诊断设备的逻辑地址
    private byte[] sourceAddress;

    // 激活类型（activation type）：用于诊断设备通知被诊断DoIP节点进入哪种类型的诊断状态。 0x00默认 0x01表示OBD 0x02~0xDF保留 0xE0OEM安全中心 0xE1~0xFF用于OEM用途
    private byte activationType;

    // 保留字段
    private byte[] reservedForFutureUse;

    // OEM保留字段 非强制
    private byte[] oemSpecific;

    public TCPRoutingActivationRequest(){
    }

    public TCPRoutingActivationRequest(byte[] sourceAddress, byte activationType, byte[] reservedForFutureUse, byte[] oemSpecific) {
        if (sourceAddress == null || sourceAddress.length != 2 || reservedForFutureUse == null || reservedForFutureUse.length != 4) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.sourceAddress = sourceAddress;
        this.activationType = activationType;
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
        this.sourceAddress = Arrays.copyOfRange(payload, 0, 2);
        this.activationType = payload[2];
        this.reservedForFutureUse = Arrays.copyOfRange(payload, 3, 7);
        this.oemSpecific = Arrays.copyOfRange(payload, 7, payload.length);
    }

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        int length = sourceAddress.length + 1 + reservedForFutureUse.length + oemSpecific.length;
        byte[] netPayload = new byte[length];
        System.arraycopy(sourceAddress, 0, netPayload, 0, sourceAddress.length);
        netPayload[2] = activationType;
        System.arraycopy(reservedForFutureUse, 0, netPayload, 3, reservedForFutureUse.length);
        System.arraycopy(oemSpecific, 0, netPayload, 7, oemSpecific.length);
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
}
