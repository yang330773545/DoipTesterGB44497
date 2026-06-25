package com.renyizhi.doip.message;

/**
 * DoIP协议消息抽象类
 */
public abstract class Message {

    private byte version;
    private byte[] payloadType;
    private byte[] payloadLength;
    private byte[] payload;

    protected Message() {
    }

    protected Message(byte version, byte[] payloadType, byte[] payloadLength, byte[] payload) {
        this.version = version;
        this.payloadType = payloadType;
        this.payloadLength = payloadLength;
        this.payload = payload;
    }

    /**
     * 编码: 将消息内容编码为DoIP协议数据帧
     *
     * @param version DoIP版本号
     * @param payloadType DoIP Payload类型
     * @param payload DoIP Payload数据
     * @return DoIP协议完整数据帧
     */
    protected byte[] encode(byte version, byte[] payloadType, byte[] payload) {
        if (payloadType == null || payloadType.length != 2 || payload == null) {
            throw new IllegalArgumentException("Invalid argument");
        }
        int len = payload.length;
        byte[] frame = new byte[len + 8];
        frame[0] = version;
        frame[1] = (byte) ~version;
        frame[2] = payloadType[0];
        frame[3] = payloadType[1];
        frame[4] = (byte) (len >> 24);
        frame[5] = (byte) (len >> 16);
        frame[6] = (byte) (len >> 8);
        frame[7] = (byte) len;
        System.arraycopy(payload, 0, frame, 8, len);
        return frame;
    }

    /**
     * 解码: 从DoIP协议原始字节数组解析出消息内容
     *
     * @param message DoIP协议原始字节数组
     */
    protected void decode(byte[] message) {
        if (message.length < 8) {
            throw new IllegalArgumentException("Invalid argument");
        }

        this.version = message[0];
        this.payloadType = new byte[2];
        this.payloadLength = new byte[4];
        this.payload = new byte[message.length - 8];
        System.arraycopy(message, 2, payloadType, 0, 2);
        System.arraycopy(message, 4, payloadLength, 0, 4);
        System.arraycopy(message, 8, payload, 0, payload.length);

        parsePayload(payload);
    }

    /**
     * 解析DOIP协议Payload内容
     */
    public abstract void parsePayload(byte[] payload);

    /**
     * 获取DOIP协议完整数据帧
     */
    public abstract byte[] getMessage();

    /**
     * 获取DOIP协议报头PayloadType
     */
    public abstract byte[] getHeaderPayloadType();
}
