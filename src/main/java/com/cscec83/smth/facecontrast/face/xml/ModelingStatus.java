package com.cscec83.smth.facecontrast.face.xml;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"fdid", "pid", "status", "customFaceLibID", "customHumanID"})
public class ModelingStatus {

    @XmlElement(name = "FDID")
    private String fdid;

    @XmlElement(name = "PID")
    private String pid;

    @XmlElement(name = "status")
    private String status;
    // 新增字段
    @XmlElement(name = "customFaceLibID", required = false)
    private String customFaceLibID;

    @XmlElement(name = "customHumanID", required = false)
    private String customHumanID;

    // Getters and Setters
    public String getFdid() {
        return fdid;
    }

    public void setFdid(String fdid) {
        this.fdid = fdid;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCustomFaceLibID() {
        return customFaceLibID;
    }

    public void setCustomFaceLibID(String customFaceLibID) {
        this.customFaceLibID = customFaceLibID;
    }

    public String getCustomHumanID() {
        return customHumanID;
    }

    public void setCustomHumanID(String customHumanID) {
        this.customHumanID = customHumanID;
    }

    @Override
    public String toString() {
        return "ModelingStatus{" +
                "fdid='" + fdid + '\'' +
                ", pid='" + pid + '\'' +
                ", status='" + status + '\'' +
                ", customFaceLibID='" + customFaceLibID + '\'' +
                ", customHumanID='" + customHumanID + '\'' +
                '}';
    }
}