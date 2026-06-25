package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * 诊断请求报文
 */
public class TcpDiagnosticMessage extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_TCP_DIAG_MESSAGE.getHeaderPayloadType();

    protected byte[] sourceAddress;
    private byte[] targetAddress;
    private byte[] diagnosticMessage;

    public TcpDiagnosticMessage() {
    }

    public TcpDiagnosticMessage(byte[] sourceAddress, byte[] targetAddress, byte[] diagnosticMessage) {
        if (sourceAddress == null || sourceAddress.length != 2 || targetAddress == null || targetAddress.length == 0 || diagnosticMessage == null) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.sourceAddress = sourceAddress;
        this.targetAddress = targetAddress;
        this.diagnosticMessage = diagnosticMessage;
    }

    @Override
    public void parsePayload(byte[] payload) {
        this.sourceAddress = Arrays.copyOfRange(payload, 0, 2);
        this.targetAddress = Arrays.copyOfRange(payload, 2, 4);
        this.diagnosticMessage = Arrays.copyOfRange(payload, 4, payload.length);
    }

    @Override
    public byte[] getMessage() {
        int length = sourceAddress.length + targetAddress.length + diagnosticMessage.length;
        byte[] netPayload = new byte[length];
        System.arraycopy(sourceAddress, 0, netPayload, 0, sourceAddress.length);
        System.arraycopy(targetAddress, 0, netPayload, 2, targetAddress.length);
        System.arraycopy(diagnosticMessage, 0, netPayload, 4, diagnosticMessage.length);
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, netPayload);
    }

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
