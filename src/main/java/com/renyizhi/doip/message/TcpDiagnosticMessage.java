package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * @Author: 33077
 * @Date: 2025-11-25 10:32
 * @Deprecated: 诊断请求
 */
public class TcpDiagnosticMessage extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_TCP_DIAG_MESSAGE;

    // 外部诊断设备的逻辑地址
    protected byte[] sourceAddress;

    // doip节点的逻辑地址
    private byte[] targetAddress;

    // 诊断信息
    private byte[] diagnosticMessage;

    public TcpDiagnosticMessage() {
    }

    public TcpDiagnosticMessage(byte[] sourceAddress, byte[] targetAddress, byte[] diagnosticMessage) {
        if (sourceAddress == null || sourceAddress.length != 2 || targetAddress == null || targetAddress.length != 2 || diagnosticMessage == null) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.sourceAddress = sourceAddress;
        this.targetAddress = targetAddress;
        this.diagnosticMessage = diagnosticMessage;
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.sourceAddress = Arrays.copyOfRange(payload, 0, 2);
        this.targetAddress = Arrays.copyOfRange(payload, 2, 4);
        this.diagnosticMessage = Arrays.copyOfRange(payload, 4, payload.length);
    }

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        int length = sourceAddress.length + targetAddress.length + diagnosticMessage.length;
        byte[] netPayload = new byte[length];
        System.arraycopy(sourceAddress, 0, netPayload, 0, sourceAddress.length);
        System.arraycopy(targetAddress, 0, netPayload, 2, targetAddress.length);
        System.arraycopy(diagnosticMessage, 0, netPayload, 4, diagnosticMessage.length);
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, netPayload);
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

    public byte[] getSourceAddress() {
        return sourceAddress;
    }

    public byte[] getTargetAddress() {
        return targetAddress;
    }

    public byte[] getDiagnosticMessage() {
        return diagnosticMessage;
    }
}
