package com.cscec83.smth.facecontrast.face.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * @author zhangping
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LaborEntity implements Serializable {

    private static final long serialVersionUID = 6L;

    /**
     * 项目
     */
    private String projectCode;

    /**
     * 项目名称
     */
    private String projectName;
    /**
     * 承包单位
     */
    private String enterpriseCode;

    /**
     * 承包单位名称
     */
    private String enterpriseName;
    /**
     * 劳务单位
     */
    private String laborCode;

    /**
     * 劳务单位名称
     */
    private String laborName;
    /**
     * 分包事项
     */
    private String subcontractThing;
    /**
     * 开始日期
     */
    
    private LocalDate startDate;
    /**
     * 结束日期
     */
    
    private LocalDate endDate;
    /**
     * 实际结束日期
     */
    
    private LocalDate actualEndDate;
    /**
     * 合同附件
     */
    private String contractFile;
    /**
     * 状态，待审批/审批中/解除中/已废弃
     */
    private String status;

    private List<LaborWorkerEntity> laborWorkerEntities;
}