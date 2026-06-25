package com.renyizhi.doip.message.header;

/**
 * DoIP头部协议版本
 */
public enum HeaderProtocolVersion {

    RESERVE((byte) 0x00, "保留版本"),
    VERSION_2010((byte) 0x01, "ISO 13400-2010"),
    VERSION_2012((byte) 0x02, "ISO 13400-2012"),
    VERSION_2019((byte) 0x03, "ISO 13400-2019"),
    DEFAULT((byte) 0xFF, "默认版本(车辆识别请求HeaderPayloadType==0x0001时使用)");

    private final byte value;
    private final String description;

    HeaderProtocolVersion(byte value, String description) {
        this.value = value;
        this.description = description;
    }

    public byte getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static HeaderProtocolVersion fromValue(byte value) {
        for (HeaderProtocolVersion version : values()) {
            if (version.value == value) {
                return version;
            }
        }
        return null;
    }
}
