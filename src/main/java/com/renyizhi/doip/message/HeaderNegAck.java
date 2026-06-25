package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * 通用报头否定响应
 */
public class HeaderNegAck extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_HEADER_NACK.getHeaderPayloadType();

    private byte headerNackCode;

    public HeaderNegAck() {
    }

    public HeaderNegAck(byte headerNackCode) {
        this.headerNackCode = headerNackCode;
    }

    @Override
    public void parsePayload(byte[] payload) {
        this.headerNackCode = payload[0];
    }

    @Override
    public byte[] getMessage() {
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, new byte[]{headerNackCode});
    }

    @Override
    public byte[] getHeaderPayloadType() {
        return this.headerPayloadType;
    }

    public byte getHeaderNackCode() {
        return headerNackCode;
    }
}
