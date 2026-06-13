package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

/**
 * @Author: 33077
 * @Date: 2025-11-25 10:25
 * @Deprecated: DoIP节点用该响应报文来向诊断设备发送电源模式信息，来告知诊断设备当前节点是否允许进行诊断。
 */
public class UdpDiagnosticPowerModeResponse extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_UDP_DIAG_POWER_MODE_RES;

    // 确定车辆是否处于诊断电源模式并准备执行可靠的诊断 0x00未就绪 0x01就绪 0x02不支持 0x03~0xFF保留
    private byte diagnosticPowerMode;

    public UdpDiagnosticPowerModeResponse() {
    }

    public UdpDiagnosticPowerModeResponse(byte diagnosticPowerMode) {
        this.diagnosticPowerMode = diagnosticPowerMode;
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.diagnosticPowerMode = payload[0];
    }

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, new byte[] {diagnosticPowerMode});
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
}
