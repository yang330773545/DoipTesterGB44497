package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * DoIP节点电源模式响应报文，告知诊断设备当前节点是否允许进行诊断
 */
public class UdpDiagnosticPowerModeResponse extends Message {

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_UDP_DIAG_POWER_MODE_RES.getHeaderPayloadType();

    private byte diagnosticPowerMode;

    public UdpDiagnosticPowerModeResponse() {
    }

    public UdpDiagnosticPowerModeResponse(byte diagnosticPowerMode) {
        this.diagnosticPowerMode = diagnosticPowerMode;
    }

    @Override
    public void parsePayload(byte[] payload) {
        this.diagnosticPowerMode = payload[0];
    }

    @Override
    public byte[] getMessage() {
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, new byte[]{diagnosticPowerMode});
    }

    @Override
    public byte[] getHeaderPayloadType() {
        return this.headerPayloadType;
    }

    public byte getDiagnosticPowerMode() {
        return diagnosticPowerMode;
    }
}
