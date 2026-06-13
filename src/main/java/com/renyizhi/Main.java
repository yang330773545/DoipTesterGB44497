package com.renyizhi;

import com.renyizhi.common.exception.DoIpException;
import com.renyizhi.gb44497.DuvonnGB44497UDS;
import com.renyizhi.gb44497.GB44497;
import com.renyizhi.gb44497.GB44497UDS;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        GB44497UDS uds = new DuvonnGB44497UDS();
        GB44497 gb44497 = new GB44497(uds, "192.168.1.108", 13400, "192.168.1.102", 13400);
        try {
            gb44497.read();
        } catch (DoIpException e) {
            System.err.println("DoIP协议错误 [" + e.getErrorCode().getCode() + "]: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("IO错误: " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("操作被中断: " + e.getMessage());
        }
    }
}
