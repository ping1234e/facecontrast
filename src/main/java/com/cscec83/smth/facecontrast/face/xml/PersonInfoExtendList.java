package com.cscec83.smth.facecontrast.face.xml;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
public class PersonInfoExtendList {
    
    @XmlElement(name = "PersonInfoExtend")
    private List<PersonInfoExtend> personInfoExtends;
    
    // Getters and Setters
    public List<PersonInfoExtend> getPersonInfoExtends() {
        return personInfoExtends;
    }

    public void setPersonInfoExtends(List<PersonInfoExtend> personInfoExtends) {
        this.personInfoExtends = personInfoExtends;
    }

    @Override
    public String toString() {
        return "PersonInfoExtendList{" +
                "personInfoExtends=" + personInfoExtends +
                '}';
    }
}