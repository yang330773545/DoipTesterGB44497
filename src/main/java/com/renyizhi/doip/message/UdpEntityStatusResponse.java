package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * @Author: 33077
 * @Date: 2025-11-25 10:13
 * @Deprecated: DoIP节点用该响应报文来向诊断设备发送状态信息
 */
public class UdpEntityStatusResponse extends Message{

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_UDP_ENTITY_STATUS_RES;

    // 节点类型 0x00表示网关 0x01表示节点 0x02~0xFF保留字段
    private byte nodeType = 0x00;

    // 允许与该实体同时TCP连接最大数
    private byte maxNumberOfSockets = 0x00;

    // 当前已建立的TCP连接数
    private byte currentNumberOfSockets = 0x00;

    // 单个逻辑请求的最大数据长度
    private byte[] maxDataSize = new byte[4];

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

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.nodeType = payload[0];
        this.maxNumberOfSockets = payload[1];
        this.currentNumberOfSockets = payload[2];
        this.maxDataSize = Arrays.copyOfRange(payload, 3, payload.length);
    }

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        int length = 1 + 1 + 1 + maxDataSize.length;
        byte[] payload = new byte[length];
        payload[0] = nodeType;
        payload[1] = maxNumberOfSockets;
        payload[2] = currentNumberOfSockets;
        System.arraycopy(maxDataSize, 0, payload, 3, maxDataSize.length);
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, payload);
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
