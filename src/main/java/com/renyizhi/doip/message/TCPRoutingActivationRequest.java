package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * TCP路由激活请求报文
 *
 * 在车辆发现阶段结束后，外部诊断设备已确定对哪个DoIP节点进行诊断，
 * 这时需要发送路由激活请求报文，在诊断设备和被诊断的DoIP节点间建立起TCP连接
 */
public class TCPRoutingActivationRequest extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_TCP_ROUTING_REQ.getHeaderPayloadType();

    private byte[] sourceAddress;
    private byte activationType;
    private byte[] reservedForFutureUse;
    private byte[] oemSpecific;

    public TCPRoutingActivationRequest() {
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

    @Override
    public void parsePayload(byte[] payload) {
        this.sourceAddress = Arrays.copyOfRange(payload, 0, 2);
        this.activationType = payload[2];
        this.reservedForFutureUse = Arrays.copyOfRange(payload, 3, 7);
        this.oemSpecific = Arrays.copyOfRange(payload, 7, payload.length);
    }

    @Override
    public byte[] getMessage() {
        int length = sourceAddress.length + 1 + reservedForFutureUse.length + oemSpecific.length;
        byte[] netPayload = new byte[length];
        System.arraycopy(sourceAddress, 0, netPayload, 0, sourceAddress.length);
        netPayload[2] = activationType;
        System.arraycopy(reservedForFutureUse, 0, netPayload, 3, reservedForFutureUse.length);
        System.arraycopy(oemSpecific, 0, netPayload, 7, oemSpecific.length);
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, netPayload);
    }

    @Override
    public byte[] getHeaderPayloadType() {
        return this.headerPayloadType;
    }
}
