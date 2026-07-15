package com.cscec83.smth.facecontrast.face.callback;

import lombok.extern.slf4j.Slf4j;

/**
 * 海康设备账号和密码
 */
@Slf4j
public class HCNetDeviceConUtil {

    // 登录IP
//    public static final String m_sDeviceIP = "192.168.10.159";    //（登录IP 例如 192.168.0.1，它可以用来组网，可以在海康后台组建由这个ip控制的某几个海康摄像头）
//    // 密码
//    public static final String PASSWORD = "zjbj@123"; //（例如 123456）
    // 登录名
    public static final String USERNAME = "admin"; //（例如 admin）

    public static final String m_sDeviceIP = "192.168.10.160";
    public static final String PASSWORD = "ZHKJ@147"; //（例如 123456）
    //设备端口号
    public static final short PORT = 8000;
}

