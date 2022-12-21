package com.sipl.mspvl.dao.service.sp.model;

import java.io.Serializable;

import lombok.Data;

@Data
public class DashboardTransaction implements Serializable {
    private static final long serialVersionUID = 1L;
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
    private String visualDefectLocation;
    private String elDefectLocation;
    private String remark1;
    private String remark2;
    private Integer sunSimulatorId;
    private Integer visualDefectCodeId;
    private Integer electricalDefectCodeId;
    private Integer gradeId;
    private Integer userId;
    private String creationTime;
    private String Tmod_1;
    private String Tmod_2;
    private String T_Object;
    private String T_MonCell;
    private String Irr_Target;
    private String T_Target;
}
