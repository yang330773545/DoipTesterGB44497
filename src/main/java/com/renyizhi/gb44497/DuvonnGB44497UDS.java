package com.renyizhi.gb44497;

import com.renyizhi.common.ByteUtils;
import com.renyizhi.common.exception.DoIpException;
import com.renyizhi.doip.message.TcpDiagnosticMessage;

import java.io.IOException;

/**
 * 都万GB44497 UDS实现
 */
public class DuvonnGB44497UDS extends GB44497UDS {

    @Override
    public void securityCheck() throws IOException, InterruptedException, DoIpException {
        byte[] requestSeed = new byte[]{(byte) 0x27, (byte) 0x01};
        sendUdsMessage(requestSeed);
        TcpDiagnosticMessage response = checkAndReceiveUDSMessage();
        byte[] udsData = response.getDiagnosticMessage();
        byte[] seed = new byte[udsData.length - 2];
        System.arraycopy(udsData, 2, seed, 0, udsData.length - 2);

        byte[] key = calculateKey(seed);

        byte[] sendKey = new byte[2 + key.length];
        sendKey[0] = (byte) 0x27;
        sendKey[1] = (byte) 0x02;
        System.arraycopy(key, 0, sendKey, 2, key.length);
        sendUdsMessage(sendKey);
        checkAndReceiveUDSMessage();
        logger.info("安全认证完成");
    }

    private byte[] calculateKey(byte[] seed) {
        // TODO: 实现具体的密钥计算逻辑
        return new byte[129];
    }

    @Override
    public void integratedJSONRetrieval() throws IOException, InterruptedException, DoIpException {
        byte[] requestIntegratedJSON = new byte[]{
                (byte) 0x31, (byte) 0x01, (byte) 0xF1, (byte) 0xAA,
                (byte) 0x20, (byte) 0x25, (byte) 0x01, (byte) 0x01,
                (byte) 0x20, (byte) 0x25, (byte) 0x01, (byte) 0x01
        };
        sendUdsMessage(requestIntegratedJSON);
        checkAndReceiveUDSMessage();

        String fileName = ByteUtils.byteArrayToAsciiString(vin) + "_CN-DSSAD_TimeStamp_TypeII.JSON";
        transmitAndVerifyFile(fileName);
    }

    @Override
    public void analysisJSONFile() {
        // TODO: 解析JSON文件
    }

    @Override
    public void videoFileRetrieval() {
        // TODO: 获取视频文件
    }
}
