package com.sipl.mspvl.models;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SunSimulatorModuleTransaction {
    private String barcode;
    private String pMax;
    private String voc;
    private String isc;
    private String voltPMax;
    private String currentPMax;
    private String ff;
    private String rserie;
    private String rshunt;
    private String irradiance;
    private String moduleEfficiency;
    private String cellEfficiency;
    private String modTemp;
    private String ambientTemp;
    private String cellArea;
    private String classLabel;
    private String classDescription;
    private Float vmp;
    private Float imp;
    private Integer id;
//	private Boolean isApprovedByAdmin;
//	private Boolean isReviewed;
//	private String reviewRemark;
    private int sunSimulatorId;
    private String sunSimulatorName;
    private LocalDateTime creationTime;
    
    private String tMod1;
    private String tMod2;
    private String tObject;
    private String tMonCell;
    private String irrTarget;
    private String tTarget;
    private String remark;
    private LocalDateTime offlineGradingTime;
}
