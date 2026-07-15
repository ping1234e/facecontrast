package com.cscec83.smth.facecontrast.face.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author zhangping
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LaborWorkerEntity implements Serializable {
    private static final long serialVersionUID = 7L;
    /**
     * 劳务关系id
     */
    private String laborId;
    /**
     * 工人id
     */
    private String userId;
    /**
     * 签署id
     */
    private String signerId;
    /**
     * 姓名
     */
    private String realname;
    /**
     * 身份证号
     */
    private String idNumber;
    /**
     * 手机号
     */
    private String phone;
    /**
     * 在场状态，在场/离场
     */
    private String status;
    /**
     * 入场时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime inDate;
    /**
     * 离场时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime outDate;
    /**
     * 用户状态，在职/离职
     */
    private String lineStatus;
    /**
     * 在职时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime onlineDate;
    /**
     * 离职时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime offlineDate;
}