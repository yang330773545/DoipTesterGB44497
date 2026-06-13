package com.renyizhi.gb44497;

import com.renyizhi.common.ByteUtils;
import com.renyizhi.common.exception.DoIpErrorCode;
import com.renyizhi.common.exception.DoIpException;
import com.renyizhi.doip.message.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * GB44497 逻辑交互
 */
public class GB44497 {

    private final Logger logger = LoggerFactory.getLogger(GB44497.class);

    private final GB44497UDS uds;

    // UDP
    private final String udpLocalIp;
    private final Integer udpLocalPort;
    private DatagramSocket ds;
    private Thread dsReceiverThread;
    private boolean udpReceiverRunning = false;

    // TCP
    private final String tcpServeIp;
    private final Integer tcpServePort;
    private Socket tcpSocket;
    private InputStream tcpInputStream;
    private OutputStream tcpOutputStream;
    private Thread tcpSocketReceiverThread;
    private boolean tcpReceiverRunning = false;

    // UDS 地址
    private byte[] testerAddress = new byte[]{0x0F, (byte) 0x80};
    private byte[] entityAddress;

    // 车架号
    private byte[] vin;

    public GB44497(GB44497UDS uds, String udpLocalIp, Integer udpLocalPort, String tcpServeIp, Integer tcpServePort) {
        this.uds = uds;
        this.udpLocalIp = udpLocalIp;
        this.udpLocalPort = udpLocalPort;
        this.tcpServeIp = tcpServeIp;
        this.tcpServePort = tcpServePort;
    }

    /**
     * 读取功能
     * @throws IOException
     * @throws InterruptedException
     * @throws DoIpException 当DoIP协议处理出错时抛出
     */
    public final void read() throws IOException, InterruptedException, DoIpException {
        try {
            this.vehicleDiscovered();
            this.establishTcpConnection();
            this.startUds();
        } finally {
            this.clear();
        }
    }

    /**
     * 步骤一 完成车辆发现  UPD交换 发现分为两种模式
     *  模式一 Gateway(Server) 主动发送 Vehicle announcement message
     *  模式二 Tester(Client)主动发送Vehicle ID request 接收 Gateway(Server) 发送 Vehicle announcement message的
     */
    private void vehicleDiscovered() throws IOException, InterruptedException, DoIpException {
        InetAddress localAddress = InetAddress.getByName(udpLocalIp);
        ds = new DatagramSocket(udpLocalPort, localAddress);

        byte[] bytes = new byte[1024];
        DatagramPacket datagramPacket = new DatagramPacket(bytes, bytes.length);

        udpReceiverRunning = true;
        dsReceiverThread = new Thread(() -> {
            while (udpReceiverRunning) {
                try {
                    ds.receive(datagramPacket);
                    int len = datagramPacket.getLength();
                    byte[] dataBytes = new byte[len];
                    System.arraycopy(datagramPacket.getData(), 0, dataBytes, 0, len);
                    uds.receiverDataQueue.put(dataBytes);
                } catch (Exception e) {
                    logger.error("步骤一车辆发现-UPD-接收数据异常", e);
                }
            }
        });
        dsReceiverThread.setDaemon(true);
        dsReceiverThread.start();

        Message vehicleIdentificationRequest = new UdpVehicleIdentificationRequest();
        InetAddress address = InetAddress.getByName("255.255.255.255");
        DatagramPacket dp = new DatagramPacket(vehicleIdentificationRequest.getMessage(), vehicleIdentificationRequest.getMessage().length, address, udpLocalPort);
        ds.send(dp);
        Thread.sleep(50);
        ds.send(dp);
        Thread.sleep(50);
        ds.send(dp);

        Thread.sleep(500);

        ds.close();
        if (dsReceiverThread != null && dsReceiverThread.isAlive()) {
            dsReceiverThread.interrupt();
            dsReceiverThread.join(1000);
        }

        List<byte[]> allDsReceiverData = new ArrayList<>();
        uds.receiverDataQueue.drainTo(allDsReceiverData);
        if (allDsReceiverData.isEmpty()) {
            throw new DoIpException(DoIpErrorCode.VEHICLE_DISCOVERY_FAILED, "没有收到车辆识别信息");
        }
        for (byte[] bytes1 : allDsReceiverData) {

            Message message = MessageFactory.getMessage(bytes1);
            if (message instanceof UdpVehicleAnnouncementMessage) {
                UdpVehicleAnnouncementMessage udpVehicleAnnouncementMessage = (UdpVehicleAnnouncementMessage) message;
                this.vin = udpVehicleAnnouncementMessage.getVin();
                logger.info("收到车架号：{}.", ByteUtils.byteArrayToAsciiString(udpVehicleAnnouncementMessage.getVin()));
            }

        }

    }

    /**
     * 步骤二 建立TCP连接
     */
    private void establishTcpConnection() throws IOException, InterruptedException, DoIpException {
        tcpSocket = new Socket(tcpServeIp, tcpServePort);
        tcpInputStream = tcpSocket.getInputStream();
        tcpOutputStream = tcpSocket.getOutputStream();
        tcpReceiverRunning = true;
        byte[] bytes = new byte[1024];
        tcpSocketReceiverThread = new Thread(() -> {
            while (tcpReceiverRunning) {
                try {
                    int len = tcpInputStream.read(bytes);
                    if (len == -1) {
                        break;
                    }
                    byte[] dataBytes = new byte[len];
                    System.arraycopy(bytes, 0, dataBytes, 0, len);
                    uds.receiverDataQueue.put(dataBytes);
                } catch (Exception e) {
                    logger.error("步骤二TCP接收数据异常", e);
                }
            }
        });
        tcpSocketReceiverThread.setDaemon(true);
        tcpSocketReceiverThread.start();

        Message tcpRoutingActivationRequest = new TCPRoutingActivationRequest(testerAddress, (byte)0, new byte[]{0x00, 0x00, 0x00, 0x00}, new byte[]{0x00, 0x00, 0x00, 0x00});
        tcpOutputStream.write(tcpRoutingActivationRequest.getMessage());

        byte[] messageBytes = uds.receiverDataQueue.poll(1, TimeUnit.SECONDS);
        if (messageBytes == null) {
            throw new DoIpException(DoIpErrorCode.TCP_CONNECTION_FAILED, "等待路由激活响应超时");
        }
        Message message = MessageFactory.getMessage(messageBytes);
        if (message instanceof TCPRoutingActivationResponse) {
            TCPRoutingActivationResponse tcpRoutingActivationResponse = (TCPRoutingActivationResponse) message;
            this.testerAddress = tcpRoutingActivationResponse.getTesterAddress();
            this.entityAddress = tcpRoutingActivationResponse.getEntityAddress();
        } else {
            throw new DoIpException(DoIpErrorCode.ROUTING_ACTIVATION_FAILED,
                    "收到非预期的消息类型: " + message.getClass().getSimpleName());
        }
    }


    /**
     * 步骤三 完成GB44497UDS部分
     */
    public void startUds() throws IOException, InterruptedException, DoIpException {
        uds.extractionComplete(testerAddress, entityAddress, vin, tcpOutputStream);
    }

    /**
     * 步骤四 清理
     */
    public final void clear() {
        udpReceiverRunning = false;
        tcpReceiverRunning = false;

        if (dsReceiverThread != null && dsReceiverThread.isAlive()) {
            dsReceiverThread.interrupt();
            try {
                dsReceiverThread.join(1000);
            } catch (InterruptedException e) {
                logger.warn("UDP接收线程中断超时", e);
            }
        }

        if (tcpSocketReceiverThread != null && tcpSocketReceiverThread.isAlive()) {
            tcpSocketReceiverThread.interrupt();
            try {
                tcpSocketReceiverThread.join(1000);
            } catch (InterruptedException e) {
                logger.warn("TCP接收线程中断超时", e);
            }
        }

        if (ds != null && !ds.isClosed()) {
            ds.close();
        }

        try {
            if (tcpOutputStream != null) {
                tcpOutputStream.close();
            }
            if (tcpInputStream != null) {
                tcpInputStream.close();
            }
            if (tcpSocket != null && !tcpSocket.isClosed()) {
                tcpSocket.close();
            }
        } catch (IOException e) {
            logger.error("关闭TCP资源失败", e);
        }

        uds.receiverDataQueue.clear();
    }

}
