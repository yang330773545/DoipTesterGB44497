package com.renyizhi.doip.message;

import com.renyizhi.doip.message.header.EHeaderPayloadType;
import com.renyizhi.doip.message.header.HeaderProtocolVersion;

import java.util.Arrays;

/**
 * 车辆声明报文/车辆识别响应报文
 *
 * 作为 0x0001/0x0002/0x0003 的响应，或主动发送的车辆声明
 */
public class UdpVehicleAnnouncementMessage extends Message {

    private static final int VIN_LENGTH = 17;
    private static final int LOGICAL_ADDRESS_LENGTH = 2;
    private static final int EID_LENGTH = 6;
    private static final int GID_LENGTH = 6;
    private static final int TOTAL_PAYLOAD_LENGTH = VIN_LENGTH + LOGICAL_ADDRESS_LENGTH + EID_LENGTH + GID_LENGTH + 2;

    private final byte[] headerPayloadType = EHeaderPayloadType.TYPE_UDP_VAM.getHeaderPayloadType();

    private byte[] vin;
    private byte[] logicalAddress;
    private byte[] eid;
    private byte[] gid;
    private byte furtherActionRequired;
    private byte syncStatus;

    public UdpVehicleAnnouncementMessage() {
    }

    public UdpVehicleAnnouncementMessage(byte[] vin, byte[] logicalAddress, byte[] eid, byte[] gid, byte furtherActionRequired, byte syncStatus) {
        if (vin == null || vin.length != VIN_LENGTH
                || logicalAddress == null || logicalAddress.length != LOGICAL_ADDRESS_LENGTH
                || eid == null || eid.length != EID_LENGTH
                || gid == null || gid.length != GID_LENGTH) {
            throw new IllegalArgumentException("Invalid argument");
        }
        this.vin = vin;
        this.logicalAddress = logicalAddress;
        this.eid = eid;
        this.gid = gid;
        this.furtherActionRequired = furtherActionRequired;
        this.syncStatus = syncStatus;
    }

    @Override
    public void parsePayload(byte[] payload) {
        int offset = 0;
        this.vin = Arrays.copyOfRange(payload, offset, offset + VIN_LENGTH);
        offset += VIN_LENGTH;
        this.logicalAddress = Arrays.copyOfRange(payload, offset, offset + LOGICAL_ADDRESS_LENGTH);
        offset += LOGICAL_ADDRESS_LENGTH;
        this.eid = Arrays.copyOfRange(payload, offset, offset + EID_LENGTH);
        offset += EID_LENGTH;
        this.gid = Arrays.copyOfRange(payload, offset, offset + GID_LENGTH);
        offset += GID_LENGTH;
        this.furtherActionRequired = payload[offset++];
        this.syncStatus = payload[offset];
    }

    @Override
    public byte[] getMessage() {
        byte[] payload = new byte[TOTAL_PAYLOAD_LENGTH];
        int offset = 0;
        System.arraycopy(vin, 0, payload, offset, VIN_LENGTH);
        offset += VIN_LENGTH;
        System.arraycopy(logicalAddress, 0, payload, offset, LOGICAL_ADDRESS_LENGTH);
        offset += LOGICAL_ADDRESS_LENGTH;
        System.arraycopy(eid, 0, payload, offset, EID_LENGTH);
        offset += EID_LENGTH;
        System.arraycopy(gid, 0, payload, offset, GID_LENGTH);
        offset += GID_LENGTH;
        payload[offset++] = furtherActionRequired;
        payload[offset] = syncStatus;
        return super.encode(HeaderProtocolVersion.VERSION_2012.getValue(), this.headerPayloadType, payload);
    }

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
