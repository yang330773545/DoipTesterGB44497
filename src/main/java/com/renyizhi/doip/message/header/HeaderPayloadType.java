package com.renyizhi.doip.message.header;

/**
 * @Author: 33077
 * @Date: 2025-11-24 17:47
 * @Deprecated: DOIP 头部信息 PayloadType
 */
public class HeaderPayloadType {

    /*
     * 节点管理相关
     */
    // 报头否定应答
    public final static byte[] TYPE_HEADER_NACK = {0x00, 0x00};
    // 车辆识别请求
    public final static byte[] TYPE_UDP_VIR = {0x00, 0x01};
    // 车辆识别请求 带EID
    public final static byte[] TYPE_UDP_VIR_EID = {0x00, 0x02};
    // 车辆识别请求 带VIN
    public final static byte[] TYPE_UDP_VIR_VIN = {0x00, 0x03};
    // 车辆声明报文/车辆识别响应报文
    public final static byte[] TYPE_UDP_VAM = {0x00, 0x04};
    // 路由激活请求报文
    public final static byte[] TYPE_TCP_ROUTING_REQ = {0x00, 0x05};
    // 路由激活响应报文
    public final static byte[] TYPE_TCP_ROUTING_RES = {0x00, 0x06};
    // 在线检查请求报文
    public final static byte[] TYPE_TCP_ALIVE_REQ = {0x00, 0x07};
    // 在线检查响应报文
    public final static byte[] TYPE_TCP_ALIVE_RES = {0x00, 0x08};

    /*
     * 节点状态相关
     */
    // 实体状态请求报文
    public final static byte[] TYPE_UDP_ENTITY_STATUS_REQ = {0x40, 0x01};
    // 实体状态响应报文
    public final static byte[] TYPE_UDP_ENTITY_STATUS_RES = {0x40, 0x02};
    // 诊断电源模式请求报文
    public final static byte[] TYPE_UDP_DIAG_POWER_MODE_REQ = {0x40, 0x03};
    // 诊断电源模式响应报文
    public final static byte[] TYPE_UDP_DIAG_POWER_MODE_RES = {0x40, 0x04};

    /*
     * 节点诊断相关
     */
    // 诊断报文
    public final static byte[] TYPE_TCP_DIAG_MESSAGE = {(byte) 0x80, 0x01};
    // 诊断报文肯定应答
    public final static byte[] TYPE_TCP_DIAG_MESSAGE_POS_ACK = {(byte) 0x80, 0x02};
    // 诊断报文否定应答
    public final static byte[] TYPE_TCP_DIAG_MESSAGE_NEG_ACK = {(byte) 0x80, 0x03};

}
