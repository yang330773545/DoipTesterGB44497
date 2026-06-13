package com.renyizhi.common.exception;

/**
 * DoIP协议错误码枚举
 */
public enum DoIpErrorCode {

    // DoIP协议错误
    MESSAGE_TOO_SHORT("DoIP消息长度不足", 0x01),
    UNSUPPORTED_VERSION("不支持的DoIP协议版本", 0x02),
    UNKNOWN_PAYLOAD_TYPE("未知的DoIP PayloadType", 0x03),
    PAYLOAD_LENGTH_INVALID("DoIP Payload长度无效", 0x04),
    PAYLOAD_LENGTH_EXCEEDED("DoIP Payload长度超过限制", 0x05),
    MESSAGE_INCOMPLETE("DoIP数据不完整", 0x06),
    UNREGISTERED_MESSAGE_TYPE("未注册的消息类型", 0x07),

    // Header NACK错误 (0x00~0x05)
    HEADER_FORMAT_ERROR("报头格式错误", 0x10),
    HEADER_UNKNOWN_PAYLOAD_TYPE("未知的有效负载类型", 0x11),
    HEADER_MESSAGE_TOO_LARGE("消息过大", 0x12),
    HEADER_MEMORY_INSUFFICIENT("内存不足", 0x13),
    HEADER_INVALID_PAYLOAD_LENGTH("有效负载长度无效", 0x14),

    // TCP诊断否定响应错误 (0x02~0x08)
    INVALID_SOURCE_ADDRESS("无效源地址", 0x20),
    UNKNOWN_TARGET_ADDRESS("未知目标地址", 0x21),
    DIAG_MESSAGE_TOO_LARGE("诊断消息过大", 0x22),
    DIAG_MEMORY_INSUFFICIENT("内存不足", 0x23),
    TARGET_UNREACHABLE("无法达到目标地址", 0x24),
    NETWORK_ERROR("网络异常", 0x25),
    TRANSPORT_PROTOCOL_ERROR("传输协议错误", 0x26),

    // UDS否定响应码 (NRC)
    UDS_NEGATIVE_RESPONSE("UDS否定响应", 0x30),
    UDS_SERVICE_NOT_SUPPORTED("服务不支持", 0x31),
    UDS_SUB_FUNCTION_NOT_SUPPORTED("子功能不支持", 0x32),
    UDS_INCORRECT_MESSAGE_LENGTH("消息长度格式错误", 0x33),
    UDS_RESPONSE_TOO_LONG("响应过大", 0x34),
    UDS_CONDITIONS_NOT_CORRECT("条件不满足", 0x35),
    UDS_REQUEST_SEQUENCE_ERROR("请求顺序错误", 0x36),
    UDS_REQUEST_OUT_OF_RANGE("请求超出范围", 0x37),
    UDS_SECURITY_ACCESS_DENIED("安全访问被拒绝", 0x38),
    UDS_INVALID_KEY("密钥无效", 0x39),
    UDS_EXCEEDED_NUMBER_OF_ATTEMPTS("超出尝试次数", 0x3A),
    UDS_REQUIRED_TIME_DELAY_NOT_EXPIRED("时间延迟未到", 0x3B),

    // 网络/连接错误
    VEHICLE_DISCOVERY_FAILED("车辆发现失败", 0x40),
    TCP_CONNECTION_FAILED("TCP连接失败", 0x41),
    ROUTING_ACTIVATION_FAILED("路由激活失败", 0x42),
    UDS_RECEIVE_TIMEOUT("UDS接收超时", 0x43),
    UDS_UNEXPECTED_MESSAGE("UDS意外消息", 0x44);

    private final String message;
    private final int code;

    DoIpErrorCode(String message, int code) {
        this.message = message;
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public int getCode() {
        return code;
    }
}
