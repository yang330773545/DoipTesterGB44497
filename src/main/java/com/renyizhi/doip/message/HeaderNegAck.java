package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * @Author: 33077
 * @Date: 2025-11-25 15:39
 * @Deprecated: 通用报头否定响应
 */
public class HeaderNegAck extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_HEADER_NACK;

    // NACK代码 0x00报头格式错误 0x01未知的有效负载类型 0x02消息过大 0x03内存不足 0x04有效负载长度无效 0x05~0xFF保留
    private byte headerNackCode;

    public HeaderNegAck() {
    }

    public HeaderNegAck(byte headerNackCode) {
        this.headerNackCode = headerNackCode;
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.headerNackCode = payload[0];
    }

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, new byte[]{headerNackCode});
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
