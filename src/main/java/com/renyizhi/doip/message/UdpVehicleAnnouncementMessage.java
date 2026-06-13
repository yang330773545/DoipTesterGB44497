package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.HeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * @Author: 33077
 * @Date: 2025-11-25 08:58
 * @Deprecated: TYPE_UDP_VAM = 0x0004   0001 0002 0003的回复(回应对应目的端口) 或者车辆声明(目的端口13400)
 */
public class UdpVehicleAnnouncementMessage extends Message {

    private final byte[] headerPayloadType = HeaderPayloadType.TYPE_UDP_VAM;

    // VIN 17字节
    private byte[] vin;
    // 逻辑地址 2字节
    private byte[] logicalAddress;
    // EID 6字节
    private byte[] eid;
    // GID 6字节
    private byte[] gid;

    // 额外操作 0x00无额外操作 0x01~0x0F保留 0x10需要路由激活以启动中央安全 0x11~0xFF可用于额外的特定OEM用途
    private byte furtherActionRequired;

    // 表示车内的DoIP节点是否已经完成了VIN或GID的同步 0x00表示已完成VIN或GID的同步 0x01表示完成(至少一种) 0x01~0x0F保留 0x10未完成VIN或GID的同步 0x11~0xFF保留
    private byte syncStatus;

    public UdpVehicleAnnouncementMessage() {
    }

    public UdpVehicleAnnouncementMessage(byte[] vin, byte[] logicalAddress, byte[] eid, byte[] gid, byte furtherActionRequired, byte syncStatus) {
        if (vin == null || vin.length != 17 || logicalAddress == null || logicalAddress.length != 2 || eid == null || eid.length != 6 || gid == null || gid.length != 6) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.vin = vin;
        this.logicalAddress = logicalAddress;
        this.eid = eid;
        this.gid = gid;
        this.furtherActionRequired = furtherActionRequired;
        this.syncStatus = syncStatus;
    }

    /**
     * 解析DOIP协议数据帧Payload内容
     *
     * @param payload
     */
    @Override
    public void parsePayload(byte[] payload) {
        this.vin = Arrays.copyOfRange(payload, 0, 17);
        this.logicalAddress = Arrays.copyOfRange(payload, 17, 19);
        this.eid = Arrays.copyOfRange(payload, 19, 25);
        this.gid = Arrays.copyOfRange(payload, 25, 31);
        this.furtherActionRequired = payload[31];
        this.syncStatus = payload[32];
    }

    /**
     * 获取DOIP协议数据帧
     *
     * @return
     */
    @Override
    public byte[] getMessage() {
        int length = 33;
        byte[] payload = new byte[length];
        System.arraycopy(vin, 0, payload, 0, 17);
        System.arraycopy(logicalAddress, 0, payload, 17, 2);
        System.arraycopy(eid, 0, payload, 19, 6);
        System.arraycopy(gid, 0, payload, 25, 6);
        payload[31] = furtherActionRequired;
        payload[32] = syncStatus;
        return super.genPayload(HeaderProtocolVersion.VERSION_2012, this.headerPayloadType, payload);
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


    public byte[] getVin() {
        return vin;
    }

    public byte[] getLogicalAddress() {
        return logicalAddress;
    }

    public byte[] getEid() {
        return eid;
    }

    public byte[] getGid() {
        return gid;
    }

    public byte getFurtherActionRequired() {
        return furtherActionRequired;
    }

    public byte getSyncStatus() {
        return syncStatus;
    }
}
