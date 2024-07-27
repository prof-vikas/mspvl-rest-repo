package com.sipl.mspvl.response;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ModuleScanResponse implements Serializable{
	private static final long serialVersionUID = 1L;
    private Integer transactionId;//
    private String moduleSerialNumber;//
    private String pMax;
    private String voc;
    private String isc;
    private String voltPMax;
    private String currentPMax;
    private String ff;
    private String rshunt;
    private String rserie;
    private String sunSimulatorName;//
    private String moduleLineName;//
    private Boolean isRejected;
    private String rejectionRemark;
    private String classDescription;
    private String ambientTemp;
    private String modTemp;
    private String moduleEfficiency;
    private String classLabel;
    private String irradiance;
    private String powerBin;
}
