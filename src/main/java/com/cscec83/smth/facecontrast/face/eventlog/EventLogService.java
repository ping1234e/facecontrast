package com.cscec83.smth.facecontrast.face.eventlog;

import com.alibaba.fastjson.JSONObject;
import com.cscec83.smth.facecontrast.common.config.ApplicationProperties;
import com.cscec83.smth.facecontrast.common.dto.Result;
import com.cscec83.smth.facecontrast.common.utils.CommonMethod;
import com.cscec83.smth.facecontrast.common.utils.HttpUtils;
import com.cscec83.smth.facecontrast.common.utils.IDNumberUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class EventLogService {
    @Autowired
    private EventLogRepository eventLogRepository;
    @Autowired
    private ApplicationProperties applicationProperties;
    private final static String LABOR_URL = "/hikvision/eventRcv";
    private final static String STATUS_INIT = "0";
    private final static String STATUS_SUCC = "1";
    private final static String STATUS_SKIP = "2";

    @Transactional(readOnly = true)
    public List<EventLog> findAllUsers() {
        return eventLogRepository.findAll();
    }

    public EventLog saveUser(EventLog eventLog) {
        eventLog.setProjectCode(applicationProperties.getProjectCode());
        eventLog.setProjectName(applicationProperties.getProjectName());
        eventLog.setStatus(STATUS_INIT);
        log.info("saveUser:{}", JSONObject.toJSONString(eventLog));
        return eventLogRepository.save(eventLog);
    }

    public void uploadEvent2Labor() {
        List<EventLog> eventLogList = eventLogRepository.findAllByStatus(STATUS_INIT);
        if (CollectionUtils.isEmpty(eventLogList)) {
            return;
        }
        for (EventLog eventLog : eventLogList) {
            // 大概率是识别不了给的临时身份证号 ，后续清洗
            if (!IDNumberUtil.isValidIdCard(eventLog.getIdNumber())) {
                eventLog.setStatus(STATUS_SKIP);
                continue;
            }

            Map<String, Object> body = new HashMap<>();
            body.put("projectCode", eventLog.getProjectCode());
            body.put("projectName", eventLog.getProjectName());
            body.put("file", eventLog.getSnapFaceUrl());
            body.put("date", eventLog.getCreateTime());
            body.put("name", CommonMethod.myTrim(eventLog.getRealname()));
            body.put("idNumber", CommonMethod.myTrim(eventLog.getIdNumber()));
            boolean flag = upload(body);
            if (flag) {
                eventLog.setDelFlag(1);
                eventLog.setStatus(STATUS_SUCC);
            }
        }
        eventLogRepository.saveAll(eventLogList);
    }


    public boolean upload(Map<String, Object> body) {
        Map<String, String> head = new HashMap<>(16);
        head.put("Content-Type", "application/json");
        try {
            log.info("上报劳务平台事件参数,{}", body);
            String content = HttpUtils.post(applicationProperties.getLaborUrl(), LABOR_URL, head, null, body);
            Result<?> result = JSONObject.parseObject(content, Result.class);
            log.info("上报劳务平台事件结果,{}", result);
            return result.isSuccess();
        } catch (Exception e) {
            log.info("上报劳务平台事件异常：{}", e.getMessage());
        }
        return false;
    }

}

