package com.cscec83.smth.facecontrast.face.callback;

import com.cscec83.smth.facecontrast.common.sdk.HCNetSDK;
import com.sun.jna.Pointer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
@Slf4j
public class FaceCompareAlarmInfoController {
    @Autowired
    HCNetSDK hCNetSDK;
    //设备信息
    HCNetSDK.NET_DVR_DEVICEINFO_V30 m_strDeviceInfo;
    //已登录设备的IP地址
    String m_sDeviceIP;
    //用户句柄
    int lUserID;
    //报警布防句柄
    int lAlarmHandle;
    //报警监听句柄
    int lListenHandle;
    //报警回调函数实现
    @Autowired
    FMSGCallBackController fMSFCallBack;


    public HCNetSDK.NET_DVR_DEVICEINFO_V30 getM_strDeviceInfo() {
        return m_strDeviceInfo;
    }

    public String getM_sDeviceIP() {
        return m_sDeviceIP;
    }

    public int getlUserID() {
        return lUserID;
    }

    public int getlAlarmHandle() {
        return lAlarmHandle;
    }

    public int getlListenHandle() {
        return lListenHandle;
    }

    /**
     * 初始化信息
     */
    @PostConstruct
    public void initInformation() {
        //初始化的参数
        lUserID = -1;
        lAlarmHandle = -1;
        lListenHandle = -1;

        //注册
        Boolean login = this.Login();
        if (login) {
            //注册成功就进行布防

            this.SetupAlarmChan();
        }
    }


    /**
     * 用户注册
     *
     * @return
     */
    public Boolean Login() {
        //初始化
        boolean initSuc = hCNetSDK.NET_DVR_Init();
        if (!initSuc) {
            log.debug("初始化失败" + "  失败原因是：" + hCNetSDK.NET_DVR_GetLastError());
        } else {
            log.debug("接口初始化成功");
        }

        m_sDeviceIP = HCNetDeviceConUtil.m_sDeviceIP;
        m_strDeviceInfo = new HCNetSDK.NET_DVR_DEVICEINFO_V30();
        int iPort = HCNetDeviceConUtil.PORT;
        lUserID = hCNetSDK.NET_DVR_Login_V30(m_sDeviceIP,
                (short) iPort, HCNetDeviceConUtil.USERNAME, HCNetDeviceConUtil.PASSWORD, m_strDeviceInfo);
        if (lUserID == -1) {
            log.debug("注册失败" + "  失败原因是：" + hCNetSDK.NET_DVR_GetLastError());
            return false;
        } else {
            log.debug("注册成功");
            return true;
        }
//        return true;
    }

    /**
     * 报警布防
     */
    public void SetupAlarmChan() {
        if (fMSFCallBack != null) {
            fMSFCallBack.setlUserID(lUserID);
            Pointer pUser = null;
//            lListenHandle = hCNetSDK.NET_DVR_StartListen_V30(null, (short) 8000, fMSFCallBack, pUser);
//            if (lListenHandle == -1) {
//                log.debug("设置回调函数失败! 失败原因是：" + hCNetSDK.NET_DVR_GetLastError());
//            }
            if (!hCNetSDK.NET_DVR_SetDVRMessageCallBack_V30(fMSFCallBack, pUser)) {
                log.debug("设置回调函数失败! 失败原因是：" + hCNetSDK.NET_DVR_GetLastError());
            }
        }
        HCNetSDK.NET_DVR_SETUPALARM_PARAM m_strAlarmInfo = new HCNetSDK.NET_DVR_SETUPALARM_PARAM();
        m_strAlarmInfo.dwSize = m_strAlarmInfo.size();
        m_strAlarmInfo.byLevel = 1;
        m_strAlarmInfo.byAlarmInfoType = 1;
        m_strAlarmInfo.write();
        lAlarmHandle = hCNetSDK.NET_DVR_SetupAlarmChan_V41(lUserID, m_strAlarmInfo);
        if (lAlarmHandle == -1) {
            log.debug("布防失败,原因是：" + hCNetSDK.NET_DVR_GetLastError());
        } else {
            log.debug("布防成功");
        }
    }

    /**
     * 报警布防
     */
    public void StopAlarmChan() {
        if (fMSFCallBack != null) {
            Pointer pUser = null;
            if (!hCNetSDK.NET_DVR_StopListen_V30(lListenHandle)) {
                log.debug("停止回调函数失败! 失败原因是：" + hCNetSDK.NET_DVR_GetLastError());
            }
        }
    }
}

