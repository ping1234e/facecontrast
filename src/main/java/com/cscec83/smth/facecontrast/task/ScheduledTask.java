package com.cscec83.smth.facecontrast.task;

import com.cscec83.smth.facecontrast.face.eventlog.EventLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ScheduledTask {
    @Autowired
    private EventLogService eventLogService;

    @Scheduled(cron = "0 0/5 * * * ?")
    public void performTaskWithCronExpression() {
        // 识别出来人的上报到劳务平台，打上删除标记
        // 未识别出来的，经过人脸数据清洗，后能识别的走上报，还是未识别的上报陌生人？
        log.info("开始上报劳务平台事件记录");
        eventLogService.uploadEvent2Labor();
    }
}
