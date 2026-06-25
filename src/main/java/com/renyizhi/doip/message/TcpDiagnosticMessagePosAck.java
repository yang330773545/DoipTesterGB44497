package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * 诊断肯定响应报文
 */
public class TcpDiagnosticMessagePosAck extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_TCP_DIAG_MESSAGE_POS_ACK.getHeaderPayloadType();

    private byte[] sourceAddress;
    private byte[] targetAddress;
    private byte ackCode;
    private byte[] diagnosticMessageData;

    public TcpDiagnosticMessagePosAck() {
    }

    public TcpDiagnosticMessagePosAck(byte[] sourceAddress, byte[] targetAddress, byte ackCode, byte[] diagnosticMessageData) {
        if (sourceAddress == null || sourceAddress.length != 2 || targetAddress == null || targetAddress.length != 2) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.sourceAddress = sourceAddress;
        this.targetAddress = targetAddress;
        this.ackCode = ackCode;
        this.diagnosticMessageData = diagnosticMessageData;
    }

    @Override
    public void parsePayload(byte[] payload) {
        this.sourceAddress = Arrays.copyOfRange(payload, 0, 2);
        this.targetAddress = Arrays.copyOfRange(payload, 2, 4);
        this.ackCode = payload[4];
        this.diagnosticMessageData = Arrays.copyOfRange(payload, 5, payload.length);
    }

    @Override
    public byte[] getMessage() {
        int length = sourceAddress.length + targetAddress.length + 1 + diagnosticMessageData.length;
        byte[] netPayload = new byte[length];
        System.arraycopy(sourceAddress, 0, netPayload, 0, sourceAddress.length);
        System.arraycopy(targetAddress, 0, netPayload, 2, targetAddress.length);
        netPayload[4] = ackCode;
        System.arraycopy(diagnosticMessageData, 0, netPayload, 5, diagnosticMessageData.length);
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

    public byte getAckCode() {
        return ackCode;
    }

    public byte[] getDiagnosticMessageData() {
        return diagnosticMessageData;
    }
}
