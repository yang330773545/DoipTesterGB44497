package com.renyizhi.doip.message.header;

/**
 * @Author: 33077
 * @Date: 2025-11-24 17:52
 * @Deprecated: 头部协议版本
 */
public class HeaderProtocolVersion {

    public static final byte VERSION_RESERVE = 0x00; // 保留版本

    public static final byte VERSION_2010 = 0x01; // iso13400-2010版本

    public static final byte VERSION_2012 = 0x02; // iso13400-2012版本

    public static final byte VERSION_2019 = 0x03; // iso13400-2019版本

    public static final byte VERSION_DEFAULT = (byte) 0xFF; // 默认版本 车辆识别请求HeaderPayloadType==0x0001 默认值
}
