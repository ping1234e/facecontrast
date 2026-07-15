package com.cscec83.smth.facecontrast.face.xml.facelib;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlRootElement(name = "FDLibBaseCfgList", namespace = "http://www.isapi.org/ver20/XMLSchema")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"fdLibBaseCfgList"})
public class FDLibBaseCfgList {

    @XmlElement(name = "FDLibBaseCfg")
    private List<FDLibBaseCfg> fdLibBaseCfgList;

    // Getters and Setters
    public List<FDLibBaseCfg> getFdLibBaseCfgList() {
        return fdLibBaseCfgList;
    }

    public void setFdLibBaseCfgList(List<FDLibBaseCfg> fdLibBaseCfgList) {
        this.fdLibBaseCfgList = fdLibBaseCfgList;
    }
}
