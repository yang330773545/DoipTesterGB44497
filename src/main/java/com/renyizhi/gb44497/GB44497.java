package com.renyizhi.gb44497;

import com.renyizhi.common.ByteUtils;
import com.renyizhi.common.exception.DoIpErrorCode;
import com.renyizhi.common.exception.DoIpException;
import com.renyizhi.doip.message.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * GB44497 协议交互主流程
 */
public class GB44497 {

    private static final Logger logger = LoggerFactory.getLogger(GB44497.class);

    private static final int UDP_BUFFER_SIZE = 1024;
    private static final int BROADCAST_COUNT = 3;
    private static final long BROADCAST_INTERVAL_MS = 50;
    private static final long POST_BROADCAST_WAIT_MS = 500;
    private static final String BROADCAST_ADDRESS = "255.255.255.255";

    private final GB44497UDS uds;

    private final String udpLocalIp;
    private final int udpLocalPort;
    private final String tcpServerIp;
    private final int tcpServerPort;

    private DatagramSocket udpSocket;
    private Thread udpReceiverThread;
    private volatile boolean udpReceiverRunning = false;

    private Socket tcpSocket;
    private Thread tcpReceiverThread;
    private volatile boolean tcpReceiverRunning = false;

    public GB44497(GB44497UDS uds, String udpLocalIp, int udpLocalPort, String tcpServerIp, int tcpServerPort) {
        this.uds = uds;
        this.udpLocalIp = udpLocalIp;
        this.udpLocalPort = udpLocalPort;
        this.tcpServerIp = tcpServerIp;
        this.tcpServerPort = tcpServerPort;
    }

    /**
     * 执行完整的GB44497诊断流程
     */
    private static final byte[] DEFAULT_TESTER_ADDRESS = new byte[]{0x0F, (byte) 0x80};

    public final void read() throws IOException, InterruptedException, DoIpException {
        try {
            vehicleDiscovery();
            establishTcpConnection();
            byte[] testerAddr = uds.sourceAddress != null ? uds.sourceAddress : DEFAULT_TESTER_ADDRESS;
            uds.extractionComplete(testerAddr, uds.targetAddress, uds.vin, uds.tcpOutputStream);
        } finally {
            cleanup();
        }
    }

    /**
     * 步骤一: 车辆发现 (UDP)
     *
     * 模式一: Gateway主动发送VehicleAnnouncementMessage
     * 模式二: Tester发送VehicleIdentificationRequest，接收Gateway的VehicleAnnouncementMessage
     */
    private void vehicleDiscovery() throws IOException, InterruptedException, DoIpException {
        InetAddress localAddress = InetAddress.getByName(udpLocalIp);
        udpSocket = new DatagramSocket(udpLocalPort, localAddress);

        startUdpReceiver();

        Message vehicleIdentificationRequest = new UdpVehicleIdentificationRequest();
        byte[] requestBytes = vehicleIdentificationRequest.getMessage();
        InetAddress broadcastAddress = InetAddress.getByName(BROADCAST_ADDRESS);
        DatagramPacket broadcastPacket = new DatagramPacket(requestBytes, requestBytes.length, broadcastAddress, udpLocalPort);

        for (int i = 0; i < BROADCAST_COUNT; i++) {
            udpSocket.send(broadcastPacket);
            if (i < BROADCAST_COUNT - 1) {
                Thread.sleep(BROADCAST_INTERVAL_MS);
            }
        }

        Thread.sleep(POST_BROADCAST_WAIT_MS);

        udpReceiverRunning = false;
        udpSocket.close();
        joinThread(udpReceiverThread);

        List<byte[]> receivedData = new ArrayList<>();
        uds.getReceiverDataQueue().drainTo(receivedData);

        if (receivedData.isEmpty()) {
            throw new DoIpException(DoIpErrorCode.VEHICLE_DISCOVERY_FAILED, "没有收到车辆识别信息");
        }

        for (byte[] data : receivedData) {
            Message message = MessageFactory.getMessage(data);
            if (message instanceof UdpVehicleAnnouncementMessage) {
                UdpVehicleAnnouncementMessage vam = (UdpVehicleAnnouncementMessage) message;
                uds.vin = vam.getVin();
                logger.info("收到车架号: {}", ByteUtils.byteArrayToAsciiString(vam.getVin()));
            }
        }
    }

    /**
     * 步骤二: 建立TCP连接并完成路由激活
     */
    private void establishTcpConnection() throws IOException, InterruptedException, DoIpException {
        tcpSocket = new Socket(tcpServerIp, tcpServerPort);
        uds.tcpOutputStream = tcpSocket.getOutputStream();

        startTcpReceiver();

        byte[] testerAddress = new byte[]{0x0F, (byte) 0x80};
        byte[] reserved = new byte[]{0x00, 0x00, 0x00, 0x00};
        byte[] oem = new byte[]{0x00, 0x00, 0x00, 0x00};
        Message routingRequest = new TCPRoutingActivationRequest(testerAddress, (byte) 0, reserved, oem);
        uds.tcpOutputStream.write(routingRequest.getMessage());

        BlockingQueue<byte[]> queue = uds.getReceiverDataQueue();
        byte[] responseBytes = queue.poll(1, TimeUnit.SECONDS);
        if (responseBytes == null) {
            throw new DoIpException(DoIpErrorCode.TCP_CONNECTION_FAILED, "等待路由激活响应超时");
        }

        Message message = MessageFactory.getMessage(responseBytes);
        if (message instanceof TCPRoutingActivationResponse) {
            TCPRoutingActivationResponse response = (TCPRoutingActivationResponse) message;
            uds.sourceAddress = response.getTesterAddress();
            uds.targetAddress = response.getEntityAddress();
            logger.info("路由激活成功, tester={}, entity={}",
                    ByteUtils.bytesToHexString(uds.sourceAddress),
                    ByteUtils.bytesToHexString(uds.targetAddress));
        } else {
            throw new DoIpException(DoIpErrorCode.ROUTING_ACTIVATION_FAILED,
                    "收到非预期的消息类型: " + message.getClass().getSimpleName());
        }
    }

    private void startUdpReceiver() {
        udpReceiverRunning = true;
        udpReceiverThread = new Thread(() -> {
            byte[] buffer = new byte[UDP_BUFFER_SIZE];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            while (udpReceiverRunning) {
                try {
                    udpSocket.receive(packet);
                    byte[] data = new byte[packet.getLength()];
                    System.arraycopy(packet.getData(), 0, data, 0, packet.getLength());
                    uds.getReceiverDataQueue().put(data);
                } catch (Exception e) {
                    if (udpReceiverRunning) {
                        logger.error("UDP接收数据异常", e);
                    }
                    break;
                }
            }
        });
        udpReceiverThread.setDaemon(true);
        udpReceiverThread.start();
    }

    private void startTcpReceiver() {
        tcpReceiverRunning = true;
        tcpReceiverThread = new Thread(() -> {
            byte[] buffer = new byte[UDP_BUFFER_SIZE];
            try {
                while (tcpReceiverRunning) {
                    int len = tcpSocket.getInputStream().read(buffer);
                    if (len == -1) {
                        break;
                    }
                    byte[] data = new byte[len];
                    System.arraycopy(buffer, 0, data, 0, len);
                    uds.getReceiverDataQueue().put(data);
                }
            } catch (Exception e) {
                if (tcpReceiverRunning) {
                    logger.error("TCP接收数据异常", e);
                }
            }
        });
        tcpReceiverThread.setDaemon(true);
        tcpReceiverThread.start();
    }

    private void cleanup() {
        udpReceiverRunning = false;
        tcpReceiverRunning = false;

        joinThread(udpReceiverThread);
        joinThread(tcpReceiverThread);

        if (udpSocket != null && !udpSocket.isClosed()) {
            udpSocket.close();
        }

        try {
            if (tcpSocket != null && !tcpSocket.isClosed()) {
                tcpSocket.close();
            }
        } catch (IOException e) {
            logger.error("关闭TCP连接失败", e);
        }

        uds.getReceiverDataQueue().clear();
    }

    private void joinThread(Thread thread) {
        if (thread != null && thread.isAlive()) {
            thread.interrupt();
            try {
                thread.join(1000);
            } catch (InterruptedException e) {
                logger.warn("线程中断超时: {}", thread.getName());
            }
        }
    }
}
