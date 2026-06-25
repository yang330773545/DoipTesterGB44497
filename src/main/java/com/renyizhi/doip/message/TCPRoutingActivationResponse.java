package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * TCP路由激活响应报文
 */
public class TCPRoutingActivationResponse extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_TCP_ROUTING_RES.getHeaderPayloadType();

    private byte[] testerAddress;
    private byte[] entityAddress;
    private byte responseCode;
    private byte[] reservedForFutureUse;
    private byte[] oemSpecific;

    public TCPRoutingActivationResponse() {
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

    @Override
    public void parsePayload(byte[] payload) {
        this.testerAddress = Arrays.copyOfRange(payload, 0, 2);
        this.entityAddress = Arrays.copyOfRange(payload, 2, 4);
        this.responseCode = payload[4];
        this.reservedForFutureUse = Arrays.copyOfRange(payload, 5, 9);
        this.oemSpecific = Arrays.copyOfRange(payload, 9, payload.length);
    }

    @Override
    public byte[] getMessage() {
        int length = testerAddress.length + entityAddress.length + 1 + reservedForFutureUse.length + oemSpecific.length;
        byte[] netPayload = new byte[length];
        System.arraycopy(testerAddress, 0, netPayload, 0, testerAddress.length);
        System.arraycopy(entityAddress, 0, netPayload, 2, entityAddress.length);
        netPayload[4] = responseCode;
        System.arraycopy(reservedForFutureUse, 0, netPayload, 5, reservedForFutureUse.length);
        System.arraycopy(oemSpecific, 0, netPayload, 9, oemSpecific.length);
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, netPayload);
    }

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
}
