package com.cscec83.smth.facecontrast.face.xml;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
public class MatchList {
    
    @XmlElement(name = "MatchElement")
    private List<MatchElement> matchElements;
    
    // Getters and Setters
    public List<MatchElement> getMatchElements() {
        return matchElements;
    }

    public void setMatchElements(List<MatchElement> matchElements) {
        this.matchElements = matchElements;
    }

    @Override
    public String toString() {
        return "MatchList{" +
                "matchElements=" + matchElements +
                '}';
    }
}