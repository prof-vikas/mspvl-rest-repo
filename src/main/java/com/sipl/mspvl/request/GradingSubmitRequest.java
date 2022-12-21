package com.sipl.mspvl.request;

import lombok.Data;

@Data
public class GradingSubmitRequest {
    private Integer transactionId;
    private String moduleSerialNumber;
    private Integer gradeId;
    private Integer visualDefectId;
    private Integer electricalDefectId;
    private String visualDefectLocation;
    private String electricalDefectLocation;
    private String remark1;
    private String remark2;
    private Boolean isApprovedByAdmin;
    private Integer userId;
}
