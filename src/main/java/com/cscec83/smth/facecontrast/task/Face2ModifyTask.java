package com.cscec83.smth.facecontrast.task;

import com.cscec83.smth.facecontrast.face.callback.FMSGCallBackController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 实现剔除无效数据
 * 实现将相似度很大的人脸合并
 * 实现将身份证不是正规的人 识别为认识的人 （全国库、公司库、其他人脸库等手段）
 */
@Slf4j
@Component
public class Face2ModifyTask {
    @Autowired
    FMSGCallBackController fMSFCallBack;

    // dlib
    // Deepface
//    @Scheduled(cron = "0 0/5 * * * ?")
    public void performTaskWithCronExpression() {
        // 获取勾选上人脸比对的人脸库处理
        // 本地算法 是个人，清洗，角度，亮度，方向等
        // 本项目全库识别
        // 公司级人脸库识别
        // 公安？
        log.debug("face merger and identify");
        fMSFCallBack.face2ModifyTask();
    }
}
