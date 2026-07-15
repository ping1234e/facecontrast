package com.cscec83.smth.facecontrast.controller;

import com.cscec83.smth.facecontrast.common.dto.Result;
import com.cscec83.smth.facecontrast.face.FaceLibManage;
import com.cscec83.smth.facecontrast.face.callback.FMSGCallBackController;
import com.cscec83.smth.facecontrast.face.eventlog.EventLogService;
import com.cscec83.smth.facecontrast.face.xml.facelib.FDLibBaseCfg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @description:
 * @author: yy
 * @create: 2023-04-27 16:44
 **/
@RestController
@RequestMapping("/hikvision")
@Slf4j
public class HikVisionController {
    @Qualifier("taskExecutor")
    @Autowired
    ThreadPoolTaskExecutor taskExecutor;
    @Autowired
    EventLogService eventLogService;
    @Autowired
    FaceLibManage faceLibManage;

    @PostMapping(value = "/uploadEvent2Labor")
    public Result<?> uploadEvent2Labor() {
        eventLogService.uploadEvent2Labor();
        return Result.ok();
    }

    @PostMapping(value = "/notification")
    public Result<?> notification(@RequestBody String jsonObject) {
        log.debug("notification,{}", jsonObject);
        return Result.ok();
    }

    /**
     * 人脸库新增
     *
     * @param projectName
     * @return
     */
    @GetMapping(value = "/face")
    public Result<?> findFace(@RequestParam String projectName) {
        log.debug("findFace,{}", projectName);
        FDLibBaseCfg faceLibByCode = faceLibManage.getFaceLibByName(projectName);
        if (faceLibByCode == null) {
            return Result.fail("");
        }
        return Result.ok(faceLibByCode.getFdid());
    }

    /**
     * 人脸库新增
     *
     * @param projectName
     * @return
     */
    @PostMapping(value = "/face")
    public Result<?> createFace(@RequestParam String projectCode, @RequestParam String projectName) {
        log.debug("createFace,{}", projectName);
        return faceLibManage.createFaceLib(projectCode, projectName);
    }

    /**
     * 人脸库删除
     *
     * @param projectName
     * @return
     */
    @DeleteMapping(value = "/face")
    public Result<?> deleteFace(@RequestParam String projectName) {
        log.debug("deleteFace,{}", projectName);
        return faceLibManage.deleteFaceLib(projectName);
    }

    /**
     * 人脸库-工人新增
     *
     * @param map
     * @return
     */
    @PostMapping(value = "/face/worker")
    public Result<?> createWorkerFace(@RequestBody Map<String, Object> map) {
        log.debug("createWorkerFace,{}", map);
        return faceLibManage.createWorkerFace(map);
    }

    /**
     * 人脸库-工人删除
     *
     * @param idNumber
     * @return
     */
    @DeleteMapping(value = "/face/worker")
    public Result<?> deleteWorkerFace(@RequestParam String idNumber) {
        log.debug("deleteWorkerFace,{}", idNumber);
        return Result.fail("未实现");
    }

    /**
     * 人脸库-工人删除
     *
     * @return
     */
    @DeleteMapping(value = "/face/test")
    public Result<?> test(@RequestParam(name = "pageNo", defaultValue = "0") Integer pageNo,
                          @RequestParam(name = "pageSize", defaultValue = "50") Integer pageSize,
                          @RequestParam(name = "uuid", required = false) String uuid,
                          @RequestParam(name = "fdid", required = false) String fdid) {
        faceLibManage.findAllFace(pageNo, pageSize, fdid, uuid, "");
        return Result.fail("未实现");
    }

    @Autowired
    FMSGCallBackController fMSFCallBack;

    /**
     * 人脸库-工人删除
     *
     * @return
     */
    @GetMapping(value = "/face/test1")
    public Result<?> test1() {
        fMSFCallBack.face2ModifyTask();
        return Result.fail("未实现");
    }
}
