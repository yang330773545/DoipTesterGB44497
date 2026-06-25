package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * DoIP实体状态响应报文
 */
public class UdpEntityStatusResponse extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_UDP_ENTITY_STATUS_RES.getHeaderPayloadType();

    private byte nodeType;
    private byte maxNumberOfSockets;
    private byte currentNumberOfSockets;
    private byte[] maxDataSize;

    public UdpEntityStatusResponse() {
    }

    public UdpEntityStatusResponse(byte nodeType, byte maxNumberOfSockets, byte currentNumberOfSockets, byte[] maxDataSize) {
        if (maxDataSize == null || maxDataSize.length != 4) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.nodeType = nodeType;
        this.maxNumberOfSockets = maxNumberOfSockets;
        this.currentNumberOfSockets = currentNumberOfSockets;
        this.maxDataSize = maxDataSize;
    }

    @Override
    public void parsePayload(byte[] payload) {
        this.nodeType = payload[0];
        this.maxNumberOfSockets = payload[1];
        this.currentNumberOfSockets = payload[2];
        this.maxDataSize = Arrays.copyOfRange(payload, 3, payload.length);
    }

    @Override
    public byte[] getMessage() {
        int length = 1 + 1 + 1 + maxDataSize.length;
        byte[] payload = new byte[length];
        payload[0] = nodeType;
        payload[1] = maxNumberOfSockets;
        payload[2] = currentNumberOfSockets;
        System.arraycopy(maxDataSize, 0, payload, 3, maxDataSize.length);
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, payload);
    }

    @Override
    public byte[] getHeaderPayloadType() {
        return this.headerPayloadType;
    }

    public byte getNodeType() {
        return nodeType;
    }

    public byte getMaxNumberOfSockets() {
        return maxNumberOfSockets;
    }

    public byte getCurrentNumberOfSockets() {
        return currentNumberOfSockets;
    }

    public byte[] getMaxDataSize() {
        return maxDataSize;
    }
}
