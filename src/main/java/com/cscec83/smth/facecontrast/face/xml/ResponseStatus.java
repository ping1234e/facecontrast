package com.cscec83.smth.facecontrast.face.xml;


import javax.xml.bind.annotation.*;

/**
 * 响应状态信息类
 * 对应XML结构：ResponseStatus
 */
@XmlRootElement(name = "ResponseStatus", namespace = "http://www.isapi.org/ver20/XMLSchema")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"requestURL", "statusCode", "statusString", "subStatusCode"})
public class ResponseStatus {

    @XmlElement(name = "requestURL", required = true)
    private String requestURL;

    @XmlElement(name = "statusCode", required = true)
    private Integer statusCode;

    @XmlElement(name = "statusString", required = true)
    private String statusString;

    @XmlElement(name = "subStatusCode", required = true)
    private String subStatusCode;

    // 无参构造函数（JAXB要求）
    public ResponseStatus() {
    }

    // 全参构造函数
    public ResponseStatus(String requestURL, Integer statusCode, String statusString, String subStatusCode) {
        this.requestURL = requestURL;
        this.statusCode = statusCode;
        this.statusString = statusString;
        this.subStatusCode = subStatusCode;
    }

    // Getters and Setters
    public String getRequestURL() {
        return requestURL;
    }

    public void setRequestURL(String requestURL) {
        this.requestURL = requestURL;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public String getStatusString() {
        return statusString;
    }

    public void setStatusString(String statusString) {
        this.statusString = statusString;
    }

    public String getSubStatusCode() {
        return subStatusCode;
    }

    public void setSubStatusCode(String subStatusCode) {
        this.subStatusCode = subStatusCode;
    }

    /**
     * 判断响应是否成功
     *
     * @return true=成功，false=失败
     */
    public boolean isSuccess() {
        return statusCode != null && statusCode == 1 && "OK".equalsIgnoreCase(statusString);
    }

    @Override
    public String toString() {
        return "ResponseStatus{" +
                "requestURL='" + requestURL + '\'' +
                ", statusCode=" + statusCode +
                ", statusString='" + statusString + '\'' +
                ", subStatusCode='" + subStatusCode + '\'' +
                '}';
    }
}
