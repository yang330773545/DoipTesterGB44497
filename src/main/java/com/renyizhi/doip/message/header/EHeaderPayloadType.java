package com.renyizhi.doip.message.header;

import java.util.Arrays;

/**
 * @Author: 33077
 * @Date: 2026-02-10 15:05
 * @Deprecated: DOIP 头部信息 PayloadType 枚举
 */
public enum EHeaderPayloadType {
    TYPE_HEADER_NACK(new byte[]{0x00, 0x00}),
    TYPE_UDP_VIR(new byte[]{0x00, 0x01}),
    TYPE_UDP_VIR_EID(new byte[]{0x00, 0x02}),
    TYPE_UDP_VIR_VIN(new byte[]{0x00, 0x03}),
    TYPE_UDP_VAM(new byte[]{0x00, 0x04}),
    TYPE_TCP_ROUTING_REQ(new byte[]{0x00, 0x05}),
    TYPE_TCP_ROUTING_RES(new byte[]{0x00, 0x06}),
    TYPE_TCP_ALIVE_REQ(new byte[]{0x00, 0x07}),
    TYPE_TCP_ALIVE_RES(new byte[]{0x00, 0x08}),
    TYPE_UDP_ENTITY_STATUS_REQ(new byte[]{0x40, 0x01}),
    TYPE_UDP_ENTITY_STATUS_RES(new byte[]{0x40, 0x02}),
    TYPE_UDP_DIAG_POWER_MODE_REQ(new byte[]{0x40, 0x03}),
    TYPE_UDP_DIAG_POWER_MODE_RES(new byte[]{0x40, 0x04}),
    TYPE_TCP_DIAG_MESSAGE(new byte[]{(byte) 0x80, 0x01}),
    TYPE_TCP_DIAG_MESSAGE_POS_ACK(new byte[]{(byte) 0x80, 0x02}),
    TYPE_TCP_DIAG_MESSAGE_NEG_ACK(new byte[]{(byte) 0x80, 0x03});

    private final byte[] headerPayloadType;

    EHeaderPayloadType(byte[] headerPayloadType) {
        this.headerPayloadType = headerPayloadType;
    }

    public byte[] getHeaderPayloadType() {
        return headerPayloadType;
    }

    public static EHeaderPayloadType getEHeaderPayloadType(byte[] headerPayloadType) {
        for (EHeaderPayloadType eHeaderPayloadType : EHeaderPayloadType.values()) {
            if (Arrays.equals(eHeaderPayloadType.getHeaderPayloadType(), headerPayloadType)) {
                return eHeaderPayloadType;
            }
        }
        return null;
    }
}
