package com.renyizhi.common;

/**
 * @Author: 33077
 * @Date: 2026-02-07 17:25
 * @Deprecated: Byte工具类
 */
public class ByteUtils {

    /**
     * 将字节数组转换为十六进制字符串
     *
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    public static String bytesToHexString(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xFF & b);
            if (hex.length() == 1) {
                hexString.append('0'); // 补零
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * 将int转换为字节数组
     *
     * @param value int值
     * @return 字节数组
     */
    public static byte[] intTo4ByteArray(int value) {
        return new byte[] {
                (byte) (value >> 24), // 高位第一个字节
                (byte) (value >> 16), // 高位第二个字节
                (byte) (value >> 8),  // 高位第三个字节
                (byte) value          // 低位第四个字节
        };
    }

    /**
     * 将int转换为字节数组
     *
     * @param value int值
     * @return 字节数组
     */
    public static byte[] intTo2ByteArray(int value) {
        return new byte[] {
                (byte) (value >> 8),  // 高位
                (byte) value          // 低位
        };
    }

    /**
     * 将字节数组转换为int TODO 没有考虑Int保存不下的情况
     *
     * @param bytes 字节数组
     * @return int值
     */
    public static int byteArrayToInt(byte[] bytes) {
        if (bytes.length == 4) {
            return (bytes[0] & 0xFF) << 24 | (bytes[1] & 0xFF) << 16 | (bytes[2] & 0xFF) << 8 | (bytes[3] & 0xFF);
        } else if (bytes.length == 3) {
            return (bytes[0] & 0xFF) << 16 | (bytes[1] & 0xFF) << 8 | (bytes[2] & 0xFF);
        } else if (bytes.length == 2) {
            return (bytes[0] & 0xFF) << 8 | (bytes[1] & 0xFF);
        } else if (bytes.length == 1) {
            return bytes[0] & 0xFF;
        }
        return 0;
    }

    /**
     * 连接字节数组
     *
     * @param arrays 字节数组
     * @return 连接后的字节数组
     */
    public static byte[] concatenateByteArrays(byte[]... arrays) {
        // 计算总长度
        int totalLength = 0;
        for (byte[] array : arrays) {
            if (array != null) {
                totalLength += array.length;
            }
        }

        // 创建结果数组
        byte[] result = new byte[totalLength];
        int offset = 0;

        // 依次复制每个数组
        for (byte[] array : arrays) {
            if (array != null) {
                System.arraycopy(array, 0, result, offset, array.length);
                offset += array.length;
            }
        }

        return result;
    }

    public static String byteArrayToAsciiString(byte[] byteArray) {
        return new String(byteArray, java.nio.charset.StandardCharsets.US_ASCII);
    }
}
