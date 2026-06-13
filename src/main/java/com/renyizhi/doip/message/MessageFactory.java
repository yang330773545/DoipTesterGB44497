package com.renyizhi.doip.message;

import com.renyizhi.common.exception.DoIpErrorCode;
import com.renyizhi.common.exception.DoIpException;
import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 消息工厂 - 负责根据原始字节数组创建对应的DoIP消息对象
 */
public class MessageFactory {

    private static final Logger logger = LoggerFactory.getLogger(MessageFactory.class);

    private static final int HEADER_MIN_LENGTH = 8;
    private static final int MAX_PAYLOAD_LENGTH = 10 * 1024 * 1024; // 10MB

    private static final Map<EHeaderPayloadType, Supplier<Message>> MESSAGE_REGISTRY = new HashMap<>();

    static {
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_HEADER_NACK, HeaderNegAck::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_UDP_VIR, UdpVehicleIdentificationRequest::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_UDP_VIR_EID, UdpVehicleIdentificationRequestWithEID::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_UDP_VIR_VIN, UdpVehicleIdentificationRequestWithVIN::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_UDP_VAM, UdpVehicleAnnouncementMessage::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_TCP_ROUTING_REQ, TCPRoutingActivationRequest::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_TCP_ROUTING_RES, TCPRoutingActivationResponse::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_TCP_ALIVE_REQ, TcpAliveCheckRequest::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_TCP_ALIVE_RES, TcpAliveCheckResponse::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_UDP_ENTITY_STATUS_REQ, UdpEntityStatusRequest::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_UDP_ENTITY_STATUS_RES, UdpEntityStatusResponse::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_UDP_DIAG_POWER_MODE_REQ, UdpDiagnosticPowerModeRequest::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_UDP_DIAG_POWER_MODE_RES, UdpDiagnosticPowerModeResponse::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_TCP_DIAG_MESSAGE, TcpDiagnosticMessage::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_TCP_DIAG_MESSAGE_POS_ACK, TcpDiagnosticMessagePosAck::new);
        MESSAGE_REGISTRY.put(EHeaderPayloadType.TYPE_TCP_DIAG_MESSAGE_NEG_ACK, TcpDiagnosticMessageNegAck::new);
    }

    /**
     * 根据原始字节数组解析并创建DoIP消息对象
     *
     * @param message 原始DoIP协议字节数组
     * @return 解析后的消息对象
     * @throws DoIpException 当数据格式不正确时抛出
     */
    public static Message getMessage(byte[] message) throws DoIpException {
        validateMessageData(message);

        byte version = validateVersion(message[0]);
        byte[] payloadType = extractPayloadType(message);
        EHeaderPayloadType ePayloadType = validatePayloadType(payloadType);
        validatePayloadLength(message);

        logger.debug("解析DoIP消息 - 版本: 0x{}, PayloadType: {}", 
                String.format("%02X", version), ePayloadType);

        Message returnMessage = createMessage(ePayloadType);
        returnMessage.genMessage(message);
        
        return returnMessage;
    }

    /**
     * 验证消息数据的基本合法性
     */
    private static void validateMessageData(byte[] message) throws DoIpException {
        if (message == null) {
            throw new DoIpException(DoIpErrorCode.MESSAGE_TOO_SHORT, "DoIP消息数据不能为null");
        }
        if (message.length < HEADER_MIN_LENGTH) {
            throw new DoIpException(DoIpErrorCode.MESSAGE_TOO_SHORT,
                    String.format("DoIP消息长度不足，最小长度为%d字节，实际长度: %d", 
                            HEADER_MIN_LENGTH, message.length));
        }
    }

    /**
     * 验证DoIP协议版本
     */
    private static byte validateVersion(byte versionByte) throws DoIpException {
        switch (versionByte) {
            case HeaderProtocolVersion.VERSION_RESERVE:
            case HeaderProtocolVersion.VERSION_2010:
            case HeaderProtocolVersion.VERSION_2012:
            case HeaderProtocolVersion.VERSION_2019:
            case HeaderProtocolVersion.VERSION_DEFAULT:
                return versionByte;
            default:
                throw new DoIpException(DoIpErrorCode.UNSUPPORTED_VERSION,
                        String.format("不支持的DoIP协议版本: 0x%s", String.format("%02X", versionByte)));
        }
    }

    /**
     * 提取PayloadType字段
     */
    private static byte[] extractPayloadType(byte[] message) {
        byte[] payloadType = new byte[2];
        System.arraycopy(message, 2, payloadType, 0, 2);
        return payloadType;
    }

    /**
     * 验证PayloadType是否合法
     */
    private static EHeaderPayloadType validatePayloadType(byte[] payloadType) throws DoIpException {
        EHeaderPayloadType ePayloadType = EHeaderPayloadType.getEHeaderPayloadType(payloadType);
        if (ePayloadType == null) {
            throw new DoIpException(DoIpErrorCode.UNKNOWN_PAYLOAD_TYPE,
                    String.format("未知的DoIP PayloadType: [0x%02X, 0x%02X]", 
                            payloadType[0], payloadType[1]));
        }
        return ePayloadType;
    }

    /**
     * 验证Payload长度
     */
    private static void validatePayloadLength(byte[] message) throws DoIpException {
        int payloadLength = ((message[4] & 0xFF) << 24) | 
                           ((message[5] & 0xFF) << 16) | 
                           ((message[6] & 0xFF) << 8) | 
                           (message[7] & 0xFF);
        
        if (payloadLength < 0) {
            throw new DoIpException(DoIpErrorCode.PAYLOAD_LENGTH_INVALID, 
                    "DoIP Payload长度不能为负数: " + payloadLength);
        }
        
        if (payloadLength > MAX_PAYLOAD_LENGTH) {
            throw new DoIpException(DoIpErrorCode.PAYLOAD_LENGTH_EXCEEDED,
                    String.format("DoIP Payload长度超过限制: %d bytes (最大允许: %d bytes)", 
                            payloadLength, MAX_PAYLOAD_LENGTH));
        }
        
        if (message.length < HEADER_MIN_LENGTH + payloadLength) {
            throw new DoIpException(DoIpErrorCode.MESSAGE_INCOMPLETE,
                    String.format("DoIP数据不完整，期望长度: %d，实际长度: %d", 
                            HEADER_MIN_LENGTH + payloadLength, message.length));
        }
    }

    /**
     * 根据PayloadType创建对应的消息对象
     */
    private static Message createMessage(EHeaderPayloadType ePayloadType) throws DoIpException {
        Supplier<Message> messageSupplier = MESSAGE_REGISTRY.get(ePayloadType);
        if (messageSupplier == null) {
            throw new DoIpException(DoIpErrorCode.UNREGISTERED_MESSAGE_TYPE,
                    String.format("未注册的消息类型: %s，请在MESSAGE_REGISTRY中注册", ePayloadType));
        }
        return messageSupplier.get();
    }
}
