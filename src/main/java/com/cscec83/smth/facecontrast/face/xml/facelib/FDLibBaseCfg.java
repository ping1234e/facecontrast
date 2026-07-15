package com.cscec83.smth.facecontrast.face.xml.facelib;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {
        "id", "fdid", "name", "thresholdValue", "customFaceLibID",
        "faceLibType", "autoUpdata", "qualityThreshold", "importFDThreshold",
        "totalFaceNum", "normalFaceNum", "abnormalFaceNum"
})
public class FDLibBaseCfg {

    @XmlElement(name = "id")
    private Integer id;

    @XmlElement(name = "FDID")
    private String fdid;

    @XmlElement(name = "name")
    private String name;

    @XmlElement(name = "thresholdValue")
    private Integer thresholdValue;

    @XmlElement(name = "customFaceLibID")
    private String customFaceLibID;

    @XmlElement(name = "faceLibType")
    private String faceLibType;

    @XmlElement(name = "autoUpdata")
    private Boolean autoUpdata;

    @XmlElement(name = "qualityThreshold")
    private Integer qualityThreshold;

    @XmlElement(name = "importFDThreshold")
    private Integer importFDThreshold;

    @XmlElement(name = "totalFaceNum")
    private Integer totalFaceNum;

    @XmlElement(name = "normalFaceNum")
    private Integer normalFaceNum;

    @XmlElement(name = "abnormalFaceNum")
    private Integer abnormalFaceNum;

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFdid() {
        return fdid;
    }

    public void setFdid(String fdid) {
        this.fdid = fdid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(Integer thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public String getCustomFaceLibID() {
        return customFaceLibID;
    }

    public void setCustomFaceLibID(String customFaceLibID) {
        this.customFaceLibID = customFaceLibID;
    }

    public String getFaceLibType() {
        return faceLibType;
    }

    public void setFaceLibType(String faceLibType) {
        this.faceLibType = faceLibType;
    }

    public Boolean getAutoUpdata() {
        return autoUpdata;
    }

    public void setAutoUpdata(Boolean autoUpdata) {
        this.autoUpdata = autoUpdata;
    }

    public Integer getQualityThreshold() {
        return qualityThreshold;
    }

    public void setQualityThreshold(Integer qualityThreshold) {
        this.qualityThreshold = qualityThreshold;
    }

    public Integer getImportFDThreshold() {
        return importFDThreshold;
    }

    public void setImportFDThreshold(Integer importFDThreshold) {
        this.importFDThreshold = importFDThreshold;
    }

    public Integer getTotalFaceNum() {
        return totalFaceNum;
    }

    public void setTotalFaceNum(Integer totalFaceNum) {
        this.totalFaceNum = totalFaceNum;
    }

    public Integer getNormalFaceNum() {
        return normalFaceNum;
    }

    public void setNormalFaceNum(Integer normalFaceNum) {
        this.normalFaceNum = normalFaceNum;
    }

    public Integer getAbnormalFaceNum() {
        return abnormalFaceNum;
    }

    public void setAbnormalFaceNum(Integer abnormalFaceNum) {
        this.abnormalFaceNum = abnormalFaceNum;
    }
}
