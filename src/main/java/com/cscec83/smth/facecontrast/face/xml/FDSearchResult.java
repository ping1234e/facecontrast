package com.cscec83.smth.facecontrast.face.xml;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlRootElement(name = "FDSearchResult", namespace = "http://www.isapi.org/ver20/XMLSchema")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {
        "searchID", "responseStatus", "responseStatusStrg",
        "numOfMatches", "totalMatches", "progress", "matchList"
})
public class FDSearchResult {

    @XmlElement(name = "searchID")
    private String searchID;

    @XmlElement(name = "responseStatus")
    private boolean responseStatus;

    @XmlElement(name = "responseStatusStrg")
    private String responseStatusStrg;

    @XmlElement(name = "numOfMatches")
    private int numOfMatches;

    @XmlElement(name = "totalMatches")
    private int totalMatches;

    @XmlElement(name = "progress")
    private int progress;

    @XmlElementWrapper(name = "MatchList")
    @XmlElement(name = "MatchElement")
    private List<MatchElement> matchList;

    /**
     * 判断是否还有更多数据
     */
    public boolean hasMore() {
        return "MORE".equalsIgnoreCase(responseStatusStrg);
    }

    /**
     * 判断是否查询完成
     */
    public boolean isComplete() {
        return "OK".equalsIgnoreCase(responseStatusStrg) || progress == 100;
    }

    /**
     * 获取总页数
     */
    public int getTotalPages(int pageSize) {
        if (totalMatches <= 0 || pageSize <= 0) return 0;
        return (int) Math.ceil((double) totalMatches / pageSize);
    }

    /**
     * 获取当前页码（估算）
     */
    public int getCurrentPage(int pageSize) {
        if (pageSize <= 0) return 1;
        return (int) Math.ceil((double) numOfMatches / pageSize);
    }

    // Getters and Setters
    public String getSearchID() {
        return searchID;
    }

    public void setSearchID(String searchID) {
        this.searchID = searchID;
    }

    public boolean isResponseStatus() {
        return responseStatus;
    }

    public void setResponseStatus(boolean responseStatus) {
        this.responseStatus = responseStatus;
    }

    public String getResponseStatusStrg() {
        return responseStatusStrg;
    }

    public void setResponseStatusStrg(String responseStatusStrg) {
        this.responseStatusStrg = responseStatusStrg;
    }

    public int getNumOfMatches() {
        return numOfMatches;
    }

    public void setNumOfMatches(int numOfMatches) {
        this.numOfMatches = numOfMatches;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public List<MatchElement> getMatchList() {
        return matchList;
    }

    public void setMatchList(List<MatchElement> matchList) {
        this.matchList = matchList;
    }

    @Override
    public String toString() {
        return "FDSearchResult{" +
                "searchID='" + searchID + '\'' +
                ", responseStatus=" + responseStatus +
                ", responseStatusStrg='" + responseStatusStrg + '\'' +
                ", numOfMatches=" + numOfMatches +
                ", totalMatches=" + totalMatches +
                ", progress=" + progress +
                ", matchList=" + matchList +
                '}';
    }
}