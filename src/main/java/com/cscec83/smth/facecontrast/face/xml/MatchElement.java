package com.cscec83.smth.facecontrast.face.xml;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {
        "fdid", "bornTime", "name", "sex", "province", "city",
        "certificateType", "certificateNumber", "picURL", "pid",
        "phoneNumber", "personInfoExtendList", "similarity", "modelStatus",
        "modelingStatus", "faceScore"  // 添加了 phoneNumber
})
public class MatchElement {

    @XmlElement(name = "FDID")
    private String fdid;

    @XmlElement(name = "bornTime")
    private String bornTime;

    @XmlElement(name = "name")
    private String name;

    @XmlElement(name = "sex")
    private String sex;

    @XmlElement(name = "province")
    private String province;

    @XmlElement(name = "city")
    private String city;

    @XmlElement(name = "certificateType")
    private String certificateType;

    @XmlElement(name = "certificateNumber")
    private String certificateNumber;

    @XmlElement(name = "picURL")
    private String picURL;

    @XmlElement(name = "PID")
    private String pid;

    @XmlElement(name = "phoneNumber")
    private String phoneNumber;

    @XmlElementWrapper(name = "PersonInfoExtendList")
    @XmlElement(name = "PersonInfoExtend")
    private List<PersonInfoExtend> personInfoExtendList;

    @XmlElement(name = "similarity")
    private Double similarity;

    @XmlElement(name = "modelStatus")
    private String modelStatus;

    @XmlElement(name = "ModelingStatus")
    private ModelingStatus modelingStatus;

    @XmlElement(name = "faceScore")
    private Integer faceScore;
    
    // Getters and Setters
    public String getFdid() {
        return fdid;
    }

    public void setFdid(String fdid) {
        this.fdid = fdid;
    }

    public String getBornTime() {
        return bornTime;
    }

    public void setBornTime(String bornTime) {
        this.bornTime = bornTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCertificateType() {
        return certificateType;
    }

    public void setCertificateType(String certificateType) {
        this.certificateType = certificateType;
    }

    public String getCertificateNumber() {
        return certificateNumber;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    public String getPicURL() {
        return picURL;
    }

    public void setPicURL(String picURL) {
        this.picURL = picURL;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public List<PersonInfoExtend> getPersonInfoExtendList() {
        return personInfoExtendList;
    }

    public void setPersonInfoExtendList(List<PersonInfoExtend> personInfoExtendList) {
        this.personInfoExtendList = personInfoExtendList;
    }

    public Double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(Double similarity) {
        this.similarity = similarity;
    }

    public String getModelStatus() {
        return modelStatus;
    }

    public void setModelStatus(String modelStatus) {
        this.modelStatus = modelStatus;
    }

    public ModelingStatus getModelingStatus() {
        return modelingStatus;
    }

    public void setModelingStatus(ModelingStatus modelingStatus) {
        this.modelingStatus = modelingStatus;
    }

    public Integer getFaceScore() {
        return faceScore;
    }

    public void setFaceScore(Integer faceScore) {
        this.faceScore = faceScore;
    }

    @Override
    public String toString() {
        return "MatchElement{" +
                "fdid='" + fdid + '\'' +
                ", bornTime='" + bornTime + '\'' +
                ", name='" + name + '\'' +
                ", sex='" + sex + '\'' +
                ", province='" + province + '\'' +
                ", city='" + city + '\'' +
                ", certificateType='" + certificateType + '\'' +
                ", certificateNumber='" + certificateNumber + '\'' +
                ", picURL='" + picURL + '\'' +
                ", pid='" + pid + '\'' +
                ", personInfoExtendList=" + personInfoExtendList +
                ", similarity='" + similarity + '\'' +
                ", modelStatus='" + modelStatus + '\'' +
                ", modelingStatus=" + modelingStatus +
                ", faceScore=" + faceScore +
                '}';
    }
}