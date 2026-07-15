package com.cscec83.smth.facecontrast.face.eventlog;


import com.cscec83.smth.facecontrast.common.dto.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "t_event_log")
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class EventLog extends BaseEntity implements Serializable {
    /**
     * 项目
     */
    private String projectCode;

    /**
     * 项目名称
     */
    private String projectName;

    //比对结果 1成功
    private byte contrastResult;
    //相似度
    private float similarity;
    //人脸库ID
    private String faceId;

    //姓名
    private String realname;
    //证件号码
    private String idNumber;
    // 生日
    private String birthday;
    //性别
    private String sex;
    //抓拍图URL
    private String snapUrl;
    //抓拍人脸子图URL
    private String snapFaceUrl;
    //人脸库人脸图的URL
    private String faceUrl;
    //上报状态 0 初始 1 上报成功 2 暂不上报
    private String status;

    private static final long serialVersionUID = 1L;

    public EventLog() {
        this.setId(UUID.randomUUID().toString().replaceAll("-", ""));
    }

}
