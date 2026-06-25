package com.renyizhi.doip.message.header;

import java.util.Arrays;

/**
 * DoIP头部Payload类型枚举
 */
public enum EHeaderPayloadType {

    TYPE_HEADER_NACK(new byte[]{0x00, 0x00}, "报头否定应答"),
    TYPE_UDP_VIR(new byte[]{0x00, 0x01}, "车辆识别请求"),
    TYPE_UDP_VIR_EID(new byte[]{0x00, 0x02}, "车辆识别请求(带EID)"),
    TYPE_UDP_VIR_VIN(new byte[]{0x00, 0x03}, "车辆识别请求(带VIN)"),
    TYPE_UDP_VAM(new byte[]{0x00, 0x04}, "车辆声明报文"),
    TYPE_TCP_ROUTING_REQ(new byte[]{0x00, 0x05}, "路由激活请求"),
    TYPE_TCP_ROUTING_RES(new byte[]{0x00, 0x06}, "路由激活响应"),
    TYPE_TCP_ALIVE_REQ(new byte[]{0x00, 0x07}, "在线检查请求"),
    TYPE_TCP_ALIVE_RES(new byte[]{0x00, 0x08}, "在线检查响应"),
    TYPE_UDP_ENTITY_STATUS_REQ(new byte[]{0x40, 0x01}, "实体状态请求"),
    TYPE_UDP_ENTITY_STATUS_RES(new byte[]{0x40, 0x02}, "实体状态响应"),
    TYPE_UDP_DIAG_POWER_MODE_REQ(new byte[]{0x40, 0x03}, "诊断电源模式请求"),
    TYPE_UDP_DIAG_POWER_MODE_RES(new byte[]{0x40, 0x04}, "诊断电源模式响应"),
    TYPE_TCP_DIAG_MESSAGE(new byte[]{(byte) 0x80, 0x01}, "诊断报文"),
    TYPE_TCP_DIAG_MESSAGE_POS_ACK(new byte[]{(byte) 0x80, 0x02}, "诊断肯定应答"),
    TYPE_TCP_DIAG_MESSAGE_NEG_ACK(new byte[]{(byte) 0x80, 0x03}, "诊断否定应答");

    private final byte[] headerPayloadType;
    private final String description;

    EHeaderPayloadType(byte[] headerPayloadType, String description) {
        this.headerPayloadType = headerPayloadType;
        this.description = description;
    }

    public byte[] getHeaderPayloadType() {
        return headerPayloadType;
    }

    public String getDescription() {
        return description;
    }

    public static EHeaderPayloadType fromPayloadType(byte[] payloadType) {
        for (EHeaderPayloadType type : values()) {
            if (Arrays.equals(type.headerPayloadType, payloadType)) {
                return type;
            }
        }
        return null;
    }
}
