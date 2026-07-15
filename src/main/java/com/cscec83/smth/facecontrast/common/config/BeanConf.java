package com.cscec83.smth.facecontrast.common.config;

import com.cscec83.smth.facecontrast.common.utils.CommonMethod;
import com.cscec83.smth.facecontrast.common.sdk.HCNetSDK;
import com.sun.jna.Native;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

@Configuration
@Slf4j
public class BeanConf {
    @Bean
    @PostConstruct
    public HCNetSDK hCNetSDK() {
        String strDllPath = "";
        if (CommonMethod.isWindows()) {
            //win系统加载库路径
            strDllPath = System.getProperty("user.dir") + "\\src\\main\\resources\\lib\\HCNetSDK.dll";
        } else if (CommonMethod.isLinux()) {
            //Linux系统加载库路径
            strDllPath = System.getProperty("user.dir") + "/src/main/resources/lib/libhcnetsdk.so";
        }
        return (HCNetSDK) Native.loadLibrary(strDllPath, HCNetSDK.class);
    }
}
