package com.cscec83.smth.facecontrast.face.xml;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"id", "enable", "value"})
public class PersonInfoExtend {
    
    @XmlElement(name = "id")
    private Integer id;
    
    @XmlElement(name = "enable")
    private boolean enable;
    
    @XmlElement(name = "value", required = false)
    private String value;
    
    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "PersonInfoExtend{" +
                "id=" + id +
                ", enable=" + enable +
                ", value='" + value + '\'' +
                '}';
    }
}