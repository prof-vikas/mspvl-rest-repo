package com.sipl.mspvl.config;

import lombok.Data;

@Data
public class MspvlModuleTransactionThresholdParameters {
    private Float voc;
    private Float isc;
    private Float ff;
    private Float rshunt;
    private Float rseries;
    private Float moduleEfficiency;
    private Float modTemp;
    private Float ambientTemp;
    private Boolean vocLessThanThreshold;
    private Boolean iscLessThanThreshold;
    private Boolean ffLessThanThreshold;
    private Boolean rshuntLessThanThreshold;
    private Boolean rseriesLessThanThreshold;
    private Boolean modEffLessThanThreshold;
    private Boolean modTempLessThanThreshold;
    private Boolean ambientTempLessThanThreshold;
}
