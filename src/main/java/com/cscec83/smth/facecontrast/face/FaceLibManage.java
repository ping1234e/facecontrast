package com.cscec83.smth.facecontrast.face;

import com.cscec83.smth.facecontrast.common.config.ApplicationProperties;
import com.cscec83.smth.facecontrast.common.dto.Result;
import com.cscec83.smth.facecontrast.common.utils.ConfigFileUtil;
import com.cscec83.smth.facecontrast.common.utils.IDNumberUtil;
import com.cscec83.smth.facecontrast.face.xml.FDSearchResult;
import com.cscec83.smth.facecontrast.face.xml.ResponseStatus;
import com.cscec83.smth.facecontrast.face.xml.facelib.FDLibBaseCfg;
import com.cscec83.smth.facecontrast.face.xml.facelib.FDLibBaseCfgList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.dom4j.DocumentException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Map;
import java.util.UUID;

/**
 * @Author: jiangxin14
 * @Date: 2024-08-09  15:05
 */
@Service
@Slf4j
public class FaceLibManage {
    //用户句柄
    int lUserID;
    @Autowired
    ISAPI isapi;
    @Autowired
    FacePicManage facePicManage;
    @Autowired
    ApplicationProperties applicationProperties;

    public void setlUserID(int lUserID) {
        this.lUserID = lUserID;
    }

    /**
     * 获取所有人脸库信息
     *
     * @param projectName
     */
    public FDLibBaseCfg getFaceLibByName(String projectName) {
        String requestUrl = "GET /ISAPI/Intelligent/FDLib";
        String xml = isapi.sdk_isapi(lUserID, requestUrl, "");
        FDLibBaseCfgList fdLibBaseCfgList = ConfigFileUtil.convertToJavaBean(xml, FDLibBaseCfgList.class);
        if (fdLibBaseCfgList != null && !CollectionUtils.isEmpty(fdLibBaseCfgList.getFdLibBaseCfgList())) {
            for (FDLibBaseCfg fdLibBaseCfg : fdLibBaseCfgList.getFdLibBaseCfgList()) {
                if (StringUtils.equals(fdLibBaseCfg.getName(), projectName)) {
                    return fdLibBaseCfg;
                }
            }
        }
        return null;
    }

    /**
     * 获取所有人脸库信息
     *
     * @param userID
     */
    public FDLibBaseCfgList getAllFaceLibInfo(int userID) {
        String requestUrl = "GET /ISAPI/Intelligent/FDLib";
        String strOutXML = isapi.sdk_isapi(userID, requestUrl, "");
        log.debug(strOutXML);
        return ConfigFileUtil.convertToJavaBean(strOutXML, FDLibBaseCfgList.class);
    }

    /**
     * 创建人脸库
     *
     * @param userID
     */
    public boolean setOneFaceLib(int userID, String id, String name) {
        /*创建一个人脸库，创建成功的返回结果里面包含FDID*/
        String requestUrl = "POST /ISAPI/Intelligent/FDLib";
        String strOutXML = isapi.sdk_isapi(userID, requestUrl, facePicManage.fDCreate_XmlCreat(id, name));
        log.debug("创建人脸库返回报文：{},{}", id, name);
        if (StringUtils.isNotBlank(strOutXML) && strOutXML.contains("FDID")) {
            return true;
        }
        return false;
    }

    /**
     * 删除一个人脸库
     * /* DELETE /ISAPI/Intelligent/FDLib/<FDID>，FDID为人脸库ID
     * 通过getAllFaceLib里面代码可以查询设备当前所有人脸库信息可以获取人脸库ID
     */
    public void deleteOneFaceLib(int userID, String FDID) {
        String requestUrl = "DELETE /ISAPI/Intelligent/FDLib/" + FDID;
        String strOutXML = isapi.sdk_isapi(userID, requestUrl, "");
        log.debug(strOutXML);
    }

    public FDSearchResult findBySmallFaceImg(int lUserID, String FDID, byte[] toByteArray) {
        String xml = null;
        try {
            xml = facePicManage.modeDataSearch(lUserID, FDID, toByteArray);
        } catch (DocumentException e) {
            log.error("小图调人员识别接口异常：{}", e.getMessage());
        }
        log.debug("小图调人员识别接口结果：{}", xml);

        return ConfigFileUtil.convertToJavaBean(xml, FDSearchResult.class);
    }

    public Result<?> deleteFaceLib(String projectName) {
        FDLibBaseCfg faceLibByCode = getFaceLibByName(projectName);
        if (faceLibByCode == null) {
            return Result.fail("不存在该项目对应的人脸库");
        }
        // 存在人脸数据不支持删除
        if (faceLibByCode.getTotalFaceNum() > 0) {
            return Result.fail("该项目对应的人脸库有" + faceLibByCode.getTotalFaceNum() + "条人脸，不支持接口删除！");
        }
        // 删除人脸库
        deleteOneFaceLib(lUserID, faceLibByCode.getFdid());
        return Result.ok();
    }

    public Result<?> createFaceLib(String projectCode, String projectName) {
        if (!setOneFaceLib(lUserID, projectCode, projectName)) {
            return Result.fail("创建人脸库失败！");
        }
        return Result.ok();
    }

    public Result<?> createWorkerFace(Map<String, Object> map) {
        String projectName = (String) map.get("projectName");
        if (StringUtils.isBlank(projectName)) {
            return Result.fail("项目名称不能为空！");
        }

        String FDID = (String) map.get("FDID");
        if (StringUtils.isBlank(FDID)) {
            FDLibBaseCfg faceLibByCode = getFaceLibByName(projectName);
            if (faceLibByCode == null) {
                return Result.fail("不存在该项目对应的人脸库");
            }
            FDID = faceLibByCode.getFdid();
            map.put("FDID", FDID);
        }
        // 名字为空，使用当前时间
        if (StringUtils.isBlank((String) map.get("name"))) {
            map.put("name", "" + System.currentTimeMillis());
        }
        String certificateNumber = (String) map.get("idNumber");
        if (StringUtils.isBlank(certificateNumber)) {
            return Result.fail("创建人脸失败，身份证不能为空！");
        }
        // 处理身份证信息
        IDNumberUtil.parseIdNumber(certificateNumber, map);
        facePicManage.createFace(lUserID, map);
        return Result.ok();
    }

    public void createFace(int lUserID, String FDID, String time, byte[] toByteArray) {
        facePicManage.createFace(lUserID, FDID, time, toByteArray);
    }

    public boolean deleteFace(int lUserID, String fdid, String pid) {
        log.debug("deleteFace,fdid:{},pid:{}", fdid, pid);
        String requestUrl = String.format("DELETE /ISAPI/Intelligent/FDLib/%s/picture/%s", fdid, pid);
        String xml = isapi.sdk_isapi(lUserID, requestUrl, "");
        ResponseStatus responseStatus = ConfigFileUtil.convertToJavaBean(xml, ResponseStatus.class);
        log.debug("deleteFace,res:{}", responseStatus);
        if (responseStatus != null && (responseStatus.isSuccess() || responseStatus.getStatusString().contains("not found"))) {
            return true;
        }
        return false;
    }

    public FDSearchResult findAllFace(int lUserID, String FDID) {
        String xml = facePicManage.searchPicInfo(lUserID, "", FDID);
        log.debug("查询所有人脸接口结果：{}", xml);
        return ConfigFileUtil.convertToJavaBean(xml, FDSearchResult.class);
    }

    public FDSearchResult findAllFace(Integer pageNo, Integer pageSize, String fdid, String uuid, String name) {
        if (StringUtils.isBlank(uuid)) {
            uuid = UUID.randomUUID().toString();
        }
        if (StringUtils.isBlank(fdid)) {
//            fdid = "3B359BC383E7447C8B05B5468C32EFA9";//159
            fdid = "86B4CD4CA79940CEB373B621222056AA";
        }

        String xml = facePicManage.searchPicInfo(lUserID, fdid, pageNo, pageSize, uuid, name);
        log.debug("查询所有人脸接口结果：{}", xml);
        return ConfigFileUtil.convertToJavaBean(xml, FDSearchResult.class);
    }
}
