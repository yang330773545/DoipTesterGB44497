package com.renyizhi.doip.message;

/**
 * @Author: 33077
 * @Date: 2025-11-24 18:12
 * @Deprecated: DOIP消息抽象类
 */
public abstract class Message {

    private byte version;
    private byte[] payloadType;
    private byte[] headerLength;
    private byte[] payload;

    protected Message() {
    }

    protected Message(byte version, byte[] payloadType, byte[] headerLength, byte[] payload) {
        this.version = version;
        this.payloadType = payloadType;
        this.headerLength = headerLength;
        this.payload = payload;
    }

    protected Message(byte[] message) {
        this.version = message[0];
        this.payloadType = new byte[2];
        this.headerLength = new byte[4];
        this.payload = new byte[message.length - 8];
        System.arraycopy(message, 2, payloadType, 0, 2);
        System.arraycopy(message, 4, headerLength, 0, 4);
        System.arraycopy(message, 8, payload, 0, payload.length);
    }

    /**
     * 生成DOIP协议数据帧
     *
     * @param version doip版本号
     * @param payloadType doip协议类型
     * @param payload doip协议数据
     * @return byte[] doip协议数据帧
     */
    protected byte[] genPayload(byte version, byte[] payloadType, byte[] payload) {
        if (payloadType == null || payloadType.length != 2 || payload == null) {
            throw new IllegalArgumentException("Invalid argument");
        }
        int len = payload.length;
        byte[] netPayload = new byte[len + 8];
        netPayload[0] = version;
        netPayload[1] = (byte)~version;
        netPayload[2] = payloadType[0];
        netPayload[3] = payloadType[1];
        netPayload[4] = (byte)(len >> 24);
        netPayload[5] = (byte)(len >> 16);
        netPayload[6] = (byte)(len >> 8);
        netPayload[7] = (byte)len;
        System.arraycopy(payload, 0, netPayload, 8, len);
        return netPayload;
    }

    /**
     * 数据帧内容转对象
     *
     * @param message doip协议数据帧
     */
    protected void genMessage(byte[] message) {
        if (message.length < 8) {
            throw new IllegalArgumentException("Invalid argument");
        }

        this.version = message[0];
        this.payloadType = new byte[2];
        this.headerLength = new byte[4];
        this.payload = new byte[message.length - 8];
        System.arraycopy(message, 2, payloadType, 0, 2);
        System.arraycopy(message, 4, headerLength, 0, 4);
        System.arraycopy(message, 8, payload, 0, payload.length);

        parsePayload(payload);
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     */
    public abstract void parsePayload(byte[] payload);

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    public abstract byte[] getMessage();

    /**
     * 获取DOIP协议报头PayloadType
     *
     * @return
     */
    public abstract byte[] getHeaderPayloadType();

}
