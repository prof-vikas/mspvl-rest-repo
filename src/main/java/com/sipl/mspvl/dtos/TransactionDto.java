package com.sipl.mspvl.dtos;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDto implements Serializable{
	private static final long serialVersionUID = 1L;
    private Integer id;
    private String moduleSerialNumber;
    private String sunSimulatorName;
    private String electricalDefect;
    private String visualDefect;
    private String visualDefectLocation;
    private String elDefectLocation;
    private String remark2;
    private String irradiance;
    private String modTemp;
    private String ambientTemp;
    private String voltPMax;
    private String currentPMax;
    private String cellArea;
    private String cellEfficiency;
    private String grade;
    private String remark;
    private String pMax;
    private String isc;
    private String voc;
    private String classDescription;
    private String ff;
    private String rserie;
    private String rshunt;
    private String moduleEfficiency;
    private String classLabel;
    private String transactionTime;
    private String user;
    private Boolean isApprovedByAdmin;
    private Boolean isReviewed;
    private String reviewRemark;
    private Boolean isRejected;
    private String rejectionRemark;
    private String tMod1;
    private String tMod2;
    private String tObject;
    private String tMonCell;
    private String irrTarget;
    private String tTarget;
    private String lineName;
    private String PowerBin;
    private Integer modeOfTransaction; 
    private LocalDateTime offlineGradingTime;
}
