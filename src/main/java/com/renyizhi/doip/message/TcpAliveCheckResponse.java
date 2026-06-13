package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * @Author: 33077
 * @Date: 2025-11-25 10:08
 * @Deprecated: 诊断仪在线检查响应报文
 */
public class TcpAliveCheckResponse extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_TCP_ALIVE_RES;

    // 外部诊断设备的逻辑地址
    private byte[] sourceAddress;

    public TcpAliveCheckResponse() {
    }

    public TcpAliveCheckResponse(byte[] sourceAddress) {
        if (sourceAddress == null || sourceAddress.length != 2) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.sourceAddress = sourceAddress;
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.sourceAddress = payload;
    }

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, sourceAddress);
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
