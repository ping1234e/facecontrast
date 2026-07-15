package com.cscec83.smth.facecontrast.face.callback;

import com.alibaba.fastjson.JSONObject;
import com.cscec83.smth.facecontrast.common.config.ApplicationProperties;
import com.cscec83.smth.facecontrast.common.sdk.HCNetSDK;
import com.cscec83.smth.facecontrast.common.utils.CommonMethod;
import com.cscec83.smth.facecontrast.common.utils.HttpUtils;
import com.cscec83.smth.facecontrast.face.FaceLibManage;
import com.cscec83.smth.facecontrast.face.eventlog.EventLog;
import com.cscec83.smth.facecontrast.face.eventlog.EventLogService;
import com.cscec83.smth.facecontrast.face.xml.FDSearchResult;
import com.cscec83.smth.facecontrast.face.xml.HikVisionPaginationHandler;
import com.cscec83.smth.facecontrast.face.xml.MatchElement;
import com.sun.jna.Pointer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报警回调函数中接收和处理数据
 */
@Component
@Slf4j
public class FMSGCallBackController implements HCNetSDK.FMSGCallBack {
    //用户句柄
    int lUserID;
    @Autowired
    FaceLibManage faceLibManage;
    @Autowired
    EventLogService eventLogService;
    @Autowired
    ApplicationProperties applicationProperties;

    public void setlUserID(int lUserID) {
        this.lUserID = lUserID;
        faceLibManage.setlUserID(lUserID);
    }

    //报警信息回调函数
    public void invoke(int lCommand, HCNetSDK.NET_DVR_ALARMER pAlarmer, Pointer pAlarmInfo, int dwBufLen, Pointer pUser) {
        log.info("触发布防事件回调：设备序列号：{},上报地址：{},报警事件类型:{}",
                new String(pAlarmer.sSerialNumber),
                new String(pAlarmer.sSocketIP), Integer.toHexString(lCommand));
        //lCommand是传的报警类型
        switch (lCommand) {
            case HCNetSDK.COMM_UPLOAD_FACESNAP_RESULT: //人脸识别结果上传
                //beforeFaceContrast(pAlarmInfo);
                break;
            case HCNetSDK.COMM_SNAP_MATCH_ALARM:    //人脸比对报警
                faceContrast(pAlarmer, pAlarmInfo, dwBufLen);
                break;
            default:
                break;
        }
    }

    private void beforeFaceContrast(Pointer pAlarmInfo) {
        HCNetSDK.NET_VCA_FACESNAP_RESULT strFaceSnapInfo = new HCNetSDK.NET_VCA_FACESNAP_RESULT();
        strFaceSnapInfo.write();
        Pointer pFaceSnapInfo = strFaceSnapInfo.getPointer();
        pFaceSnapInfo.write(0, pAlarmInfo.getByteArray(0, strFaceSnapInfo.size()), 0, strFaceSnapInfo.size());
        strFaceSnapInfo.read();

        //事件时间
        String strAbsTime = CommonMethod.parseTime(strFaceSnapInfo.dwAbsTime);

        //人脸属性信息
        String sFaceAlarmInfo = "存储地址：" + new String(strFaceSnapInfo.sStorageIP)
                + ",Abs时间:" + strAbsTime
                + ",是否戴口罩：" + strFaceSnapInfo.struFeature.byMask
                + ",是否戴眼镜：" + strFaceSnapInfo.struFeature.byEyeGlass
                + ",是否微笑：" + strFaceSnapInfo.struFeature.bySmile
                + ",性别：" + strFaceSnapInfo.struFeature.bySex
                + ",res：" + new String(strFaceSnapInfo.struFeature.byRes)
                + ",人脸评分：" + strFaceSnapInfo.dwFaceScore
                + ",是否活体：" + strFaceSnapInfo.byLivenessDetectionStatus
                + ",脸图质量：" + strFaceSnapInfo.byFacePicQuality;

        log.info("识别到人员，{}->原始报文：{}，解析出的人脸信息：{}", strAbsTime, JSONObject.toJSONString(strFaceSnapInfo), sFaceAlarmInfo);

        //人脸测温信息
        if (strFaceSnapInfo.byAddInfo == 1) {
            HCNetSDK.NET_VCA_FACESNAP_ADDINFO strAddInfo = new HCNetSDK.NET_VCA_FACESNAP_ADDINFO();
            strAddInfo.write();
            Pointer pAddInfo = strAddInfo.getPointer();
            pAddInfo.write(0, strFaceSnapInfo.pAddInfoBuffer.getByteArray(0, strAddInfo.size()), 0, strAddInfo.size());
            strAddInfo.read();

            String sTemperatureInfo = "测温是否开启：" + strAddInfo.byFaceSnapThermometryEnabled + "人脸温度：" + strAddInfo.fFaceTemperature + "温度是否异常" + strAddInfo.byIsAbnomalTemperature + "报警温度阈值：" + strAddInfo.fAlarmTemperature;
            log.info("人脸温度信息:" + sTemperatureInfo);

        }
        try {
            SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmssSSS");//设置日期格式
            String time = df.format(new Date());// new Date()为获取当前系统时间
            //人脸图片写文件
            FileOutputStream small = new FileOutputStream(applicationProperties.getPicPath() + time + "small.jpg");
            FileOutputStream big = new FileOutputStream(applicationProperties.getPicPath() + time + "big.jpg");
            try {
                small.write(strFaceSnapInfo.pBuffer1.getByteArray(0, strFaceSnapInfo.dwFacePicLen), 0, strFaceSnapInfo.dwFacePicLen);
                small.close();


            } catch (IOException ex) {
                ex.printStackTrace();
            }
            try {
                big.write(strFaceSnapInfo.pBuffer2.getByteArray(0, strFaceSnapInfo.dwBackgroundPicLen), 0, strFaceSnapInfo.dwBackgroundPicLen);
                big.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
//            String fdid = "3B359BC383E7447C8B05B5468C32EFA9";//159
            String fdid = "86B4CD4CA79940CEB373B621222056AA";
            // 人脸质量30以上，可以根据项目设置，此处改为读配置 TODO
            if (strFaceSnapInfo.dwFaceScore >= 30) {
//                        String allFaceLibInfo = faceLibManage.getAllFaceLibInfo(lUserID);
//                        log.info(allFaceLibInfo);

                // 所有库识别
                // 判断这次是不是对比成功过了 ，如果此处能识别到，则人脸对比结果已经记录，此处不处理
                FDSearchResult bySmallFaceImg = faceLibManage.findBySmallFaceImg(lUserID, fdid, strFaceSnapInfo.pBuffer1.getByteArray(0, strFaceSnapInfo.dwFacePicLen));
                if (bySmallFaceImg != null && bySmallFaceImg.getMatchList() != null && !CollectionUtils.isEmpty(bySmallFaceImg.getMatchList())) {
                    // 识别的多条，大概率是一个人，删除评分低的
//                    bySmallFaceImg.getMatchList().sort(Comparator.comparing(MatchElement::getFaceScore));
                    if (bySmallFaceImg.getMatchList().size() > 1) {
                        for (int i = 1; i < bySmallFaceImg.getMatchList().size(); i++) {
                            MatchElement matchElement = bySmallFaceImg.getMatchList().get(i);
                            if (matchElement.getSimilarity() > 80) {
                                boolean b = faceLibManage.deleteFace(lUserID, matchElement.getFdid(), matchElement.getPid());
                                log.debug("小图识别到多人，将相似度大于80的{}删除", matchElement.getCertificateNumber());
                            }
                        }
                    }
                } else {
                    // 识别不到就放到陌生人库
                    // 两种场景 （全部记录为陌生人，后续数据清洗）
                    // 1认识的陌生人
                    // 2真的陌生人
                    faceLibManage.createFace(lUserID, fdid, time, strFaceSnapInfo.pBuffer1.getByteArray(0, strFaceSnapInfo.dwFacePicLen));
                }
            }
        } catch (FileNotFoundException ex) {
            ex.printStackTrace();
        }
    }

    private void faceContrast(HCNetSDK.NET_DVR_ALARMER pAlarmer, Pointer pAlarmInfo, int dwBufLen) {
        HCNetSDK.NET_VCA_FACESNAP_MATCH_ALARM strFaceSnapMatch = new HCNetSDK.NET_VCA_FACESNAP_MATCH_ALARM();
        strFaceSnapMatch.write();
        Pointer pFaceSnapMatch = strFaceSnapMatch.getPointer();
        pFaceSnapMatch.write(0, pAlarmInfo.getByteArray(0, strFaceSnapMatch.size()), 0, strFaceSnapMatch.size());
        strFaceSnapMatch.read();
        //比对结果，0-保留，1-比对成功，2-比对失败
        String sFaceSnapMatchInfo = "比对结果：" + strFaceSnapMatch.byContrastStatus + ",相似度：" + strFaceSnapMatch.fSimilarity;
        String sTime = CommonMethod.parseTime(strFaceSnapMatch.struSnapInfo.dwAbsTime); //报警绝对时间
        log.info("人脸对比结果，{}，{}", sTime, sFaceSnapMatchInfo);

        EventLog eventLog = new EventLog();
        eventLog.setContrastResult(strFaceSnapMatch.byContrastStatus);
        eventLog.setSimilarity(strFaceSnapMatch.fSimilarity);
        if (strFaceSnapMatch.struBlockListInfo.dwFDIDLen > 0) {
            long offset1 = 0;
            ByteBuffer buffers1 = strFaceSnapMatch.struBlockListInfo.pFDID.getByteBuffer(offset1, strFaceSnapMatch.struBlockListInfo.dwFDIDLen);
            byte[] bytes1 = new byte[strFaceSnapMatch.struBlockListInfo.dwFDIDLen];
            buffers1.get(bytes1);
            eventLog.setFaceId(new String(bytes1));
            String ss = new String(strFaceSnapMatch.struBlockListInfo.struBlockListInfo.struAttribute.byBirthDate);
            ss = CommonMethod.myTrim(ss);
            if (StringUtils.isNotEmpty(ss)) {
                eventLog.setBirthday(ss);
            }

//            CharsetUtils.debugAllDecodings(strFaceSnapMatch.struBlockListInfo.struBlockListInfo.struAttribute.byName);
            String name = new String(strFaceSnapMatch.struBlockListInfo.struBlockListInfo.struAttribute.byName, Charset.forName("GBK"));
            log.debug("识别的人的姓名为：{}", name);
            // 防止名字出现空格
            eventLog.setRealname(CommonMethod.myTrim(name));
            String ss2 = new String(strFaceSnapMatch.struBlockListInfo.struBlockListInfo.struAttribute.byCertificateNumber);
            eventLog.setIdNumber(CommonMethod.myTrim(ss2));
            String ss3 = new String(strFaceSnapMatch.struBlockListInfo.struBlockListInfo.struAttribute.byRes2);
            eventLog.setRemark(CommonMethod.myTrim(ss3));
            String ss4 = strFaceSnapMatch.struBlockListInfo.struBlockListInfo.struAttribute.bySex == 0 ? "男" : "女";
            eventLog.setSex(ss4);
        }

        //人脸比对报警图片保存，图片格式URL格式
        if ((strFaceSnapMatch.dwSnapPicLen > 0) && (strFaceSnapMatch.byPicTransType == 1)) {

            long offset = 0;
            ByteBuffer buffers = strFaceSnapMatch.pSnapPicBuffer.getByteBuffer(offset, strFaceSnapMatch.dwSnapPicLen);
            byte[] bytes = new byte[strFaceSnapMatch.dwSnapPicLen];
            buffers.rewind();
            buffers.get(bytes);
            String SnapPicUrl = new String(bytes);
            eventLog.setSnapUrl(SnapPicUrl);
        }
        if ((strFaceSnapMatch.struSnapInfo.dwSnapFacePicLen > 0) && (strFaceSnapMatch.byPicTransType == 1)) {
            long offset = 0;
            ByteBuffer buffers = strFaceSnapMatch.struSnapInfo.pBuffer1.getByteBuffer(offset, strFaceSnapMatch.struSnapInfo.dwSnapFacePicLen);
            byte[] bytes = new byte[strFaceSnapMatch.struSnapInfo.dwSnapFacePicLen];
            buffers.rewind();
            buffers.get(bytes);
            String SnapPicUrl = new String(bytes);
            eventLog.setSnapFaceUrl(SnapPicUrl);
        }
        if ((strFaceSnapMatch.struBlockListInfo.dwBlockListPicLen > 0) && (strFaceSnapMatch.byPicTransType == 1)) {

            long offset = 0;
            ByteBuffer buffers = strFaceSnapMatch.struBlockListInfo.pBuffer1.getByteBuffer(offset, strFaceSnapMatch.struBlockListInfo.dwBlockListPicLen);
            byte[] bytes = new byte[strFaceSnapMatch.struBlockListInfo.dwBlockListPicLen];
            buffers.rewind();
            buffers.get(bytes);
            String SnapPicUrl = new String(bytes);
            eventLog.setFaceUrl(SnapPicUrl);
        }

        // 比对识别记录陌生人
        if (strFaceSnapMatch.byContrastStatus == 2) {
            if ((strFaceSnapMatch.struSnapInfo.dwSnapFacePicLen > 0) && (strFaceSnapMatch.byPicTransType == 1)) {
                String fdid = "86B4CD4CA79940CEB373B621222056AA";
                SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmssSSS");//设置日期格式
                String time = df.format(new Date());

                long offset = 0;
                ByteBuffer buffers = strFaceSnapMatch.struSnapInfo.pBuffer1.getByteBuffer(offset, strFaceSnapMatch.struSnapInfo.dwSnapFacePicLen);
                byte[] bytes = new byte[strFaceSnapMatch.struSnapInfo.dwSnapFacePicLen];
                buffers.rewind();
                buffers.get(bytes);
                String SnapPicUrl = new String(bytes);
                try {
                    faceLibManage.createFace(lUserID, fdid, time, HttpUtils.downloadImageWithDigestAuth(SnapPicUrl, HCNetDeviceConUtil.USERNAME, HCNetDeviceConUtil.PASSWORD));
                } catch (IOException e) {
                    log.error("人脸对比创建陌生人失败！{}", e.getMessage());
                }

                eventLog.setRealname(time);
                eventLog.setIdNumber(time);
                eventLog.setSex("女");
            }
        }

        eventLogService.saveUser(eventLog);
    }

    public void face2ModifyTask() {
        // 分页查询
        String uuid = UUID.randomUUID().toString();
        int pageNo = 0;
        int pageSize = 50;

        List<MatchElement> allFaceByPage = getAllFaceByPage(uuid, pageNo, pageSize);
        // 默认人员，陌生人
        List<MatchElement> collect1 = allFaceByPage.stream().filter(a -> a.getPhoneNumber().equals("12345678901")
        ).collect(Collectors.toList());
//        // 基本上是认识的人
//        List<MatchElement> collect2 = allFaceByPage.stream().filter(a -> !a.getPhoneNumber().equals("12345678901")
//        ).collect(Collectors.toList());
        Map<String, List<String>> map = new HashMap<>(16);
        for (MatchElement element : collect1) {
            byte[] bt = CommonMethod.toByteArrayUrl(element.getPicURL());
            //                String fdid = "3B359BC383E7447C8B05B5468C32EFA9";//159
            String fdid = "86B4CD4CA79940CEB373B621222056AA";
            FDSearchResult bySmallFaceImg = faceLibManage.findBySmallFaceImg(lUserID, fdid, bt);
            if (bySmallFaceImg != null && bySmallFaceImg.getMatchList() != null && !CollectionUtils.isEmpty(bySmallFaceImg.getMatchList())) {
                // 识别的多条，大概率是一个人，删除评分低的
                bySmallFaceImg.getMatchList().sort(Comparator.comparing(MatchElement::getFaceScore));
                if (bySmallFaceImg.getMatchList().size() > 1) {
                    String id = bySmallFaceImg.getMatchList().get(0).getCertificateNumber();
                    map.put(id, new ArrayList<>());
                    for (int i = 1; i < bySmallFaceImg.getMatchList().size(); i++) {
                        MatchElement matchElement = bySmallFaceImg.getMatchList().get(i);
                        if (matchElement.getSimilarity() > 80) {
                            boolean b = faceLibManage.deleteFace(lUserID, matchElement.getFdid(), matchElement.getPid());
                            log.debug("小图识别到多人，将相似度大于80的{}删除", matchElement.getCertificateNumber());
                            map.get(id).add(matchElement.getCertificateNumber());
                        }
                    }
                }
            }
        }
        log.debug("all,{}", map);
        //                        String allFaceLibInfo = faceLibManage.getAllFaceLibInfo(lUserID);
//                        log.info(allFaceLibInfo);
        // 所有库识别

    }

    private List<MatchElement> getAllFaceByPage(String uuid, int pageNo, int pageSize) {
        HikVisionPaginationHandler paginationHandler = new HikVisionPaginationHandler();

        // 第一次查询
        FDSearchResult firstPage = faceLibManage.findAllFace(pageNo, pageSize, "", uuid, "");
        paginationHandler.processPage(firstPage);

        // 循环获取所有分页
        while (paginationHandler.hasMore(firstPage)) {
            // 使用searchID获取下一页
            FDSearchResult nextPage = faceLibManage.findAllFace(paginationHandler.getCurrentPage() + 1, pageSize, "", uuid, "");
            paginationHandler.processPage(nextPage);
        }

        return paginationHandler.getAllResults();
    }
}
