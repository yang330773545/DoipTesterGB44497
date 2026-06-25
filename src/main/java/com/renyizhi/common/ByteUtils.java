package com.renyizhi.common;

import java.nio.charset.StandardCharsets;

/**
 * 字节操作工具类
 */
public final class ByteUtils {

    private ByteUtils() {
    }

    /**
     * 将字节数组转换为十六进制字符串
     */
    public static String bytesToHexString(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xFF & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * 将int转换为4字节数组 (大端序)
     */
    public static byte[] intTo4ByteArray(int value) {
        return new byte[]{
                (byte) (value >> 24),
                (byte) (value >> 16),
                (byte) (value >> 8),
                (byte) value
        };
    }

    /**
     * 将int转换为2字节数组 (大端序)
     */
    public static byte[] intTo2ByteArray(int value) {
        return new byte[]{
                (byte) (value >> 8),
                (byte) value
        };
    }

    /**
     * 将字节数组转换为int (大端序, 支持1~4字节)
     */
    public static int byteArrayToInt(byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > 4) {
            return 0;
        }
        int result = 0;
        for (byte b : bytes) {
            result = (result << 8) | (b & 0xFF);
        }
        return result;
    }

    /**
     * 连接多个字节数组
     */
    public static byte[] concatenateByteArrays(byte[]... arrays) {
        int totalLength = 0;
        for (byte[] array : arrays) {
            if (array != null) {
                totalLength += array.length;
            }
        }

        byte[] result = new byte[totalLength];
        int offset = 0;
        for (byte[] array : arrays) {
            if (array != null) {
                System.arraycopy(array, 0, result, offset, array.length);
                offset += array.length;
            }
        }
        return result;
    }

    /**
     * 将字节数组转换为ASCII字符串
     */
    public static String byteArrayToAsciiString(byte[] byteArray) {
        return new String(byteArray, StandardCharsets.US_ASCII);
    }
}
