package com.sipl.mspvl.config;

import java.time.LocalDateTime;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.ThresholdParameter;
import com.sipl.mspvl.dao.service.ThresholdSerivce;
import com.sipl.mspvl.dtos.ThresholdParameterDto;
import com.sipl.mspvl.response.ThresholdApiResponse;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
@Service
public class ThresholdParamtersConfig {
    private int id;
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
    private String createdBy;
    private LocalDateTime createdTime;
    private String modifiedBy;
    private LocalDateTime modifiedTime;
    private Boolean isActive;

    @Autowired
    private ThresholdSerivce thresholdService;

    public void updateThresholdParametersInConfig(ThresholdParameter updatedThresholdParameters) {
	id = updatedThresholdParameters.getId();
	voc = updatedThresholdParameters.getVoc();
	isc = updatedThresholdParameters.getIsc();
	ff = updatedThresholdParameters.getFf();
	rshunt = updatedThresholdParameters.getRshunt();
	rseries = updatedThresholdParameters.getRseries();
	moduleEfficiency = updatedThresholdParameters.getModuleEfficiency();
	modTemp = updatedThresholdParameters.getModTemp();
	ambientTemp = updatedThresholdParameters.getAmbientTemp();
	vocLessThanThreshold = updatedThresholdParameters.getVocLessThanThreshold();
	iscLessThanThreshold = updatedThresholdParameters.getIscLessThanThreshold();
	ffLessThanThreshold = updatedThresholdParameters.getFfLessThanThreshold();
	rshuntLessThanThreshold = updatedThresholdParameters.getRshuntLessThanThreshold();
	rseriesLessThanThreshold = updatedThresholdParameters.getRseriesLessThanThreshold();
	modEffLessThanThreshold = updatedThresholdParameters.getModEffLessThanThreshold();
	modTempLessThanThreshold = updatedThresholdParameters.getModTempLessThanThreshold();
	ambientTempLessThanThreshold = updatedThresholdParameters.getAmbientTempLessThanThreshold();
	createdBy = updatedThresholdParameters.getCreatedBy();
	createdTime = updatedThresholdParameters.getCreatedTime();
	modifiedBy = updatedThresholdParameters.getModifiedBy();
	modifiedTime = updatedThresholdParameters.getModifiedTime();
	isActive = updatedThresholdParameters.getIsActive();
    }

    @PostConstruct
    private void initlaizeThresholdParameters() {
	log.info("In method initlaizeThresholdParamters");
	final ThresholdApiResponse thresholdApiResponse = thresholdService.getThresholdParameters();
	ThresholdParameterDto thresholdParameters = thresholdApiResponse.getThresholdParameterDto();
	id = thresholdParameters.getId();
	voc = thresholdParameters.getVoc();
	isc = thresholdParameters.getIsc();
	ff = thresholdParameters.getFf();
	rshunt = thresholdParameters.getRshunt();
	rseries = thresholdParameters.getRseries();
	moduleEfficiency = thresholdParameters.getModuleEfficiency();
	modTemp = thresholdParameters.getModTemp();
	ambientTemp = thresholdParameters.getAmbientTemp();
	vocLessThanThreshold = thresholdParameters.getVocLessThanThreshold();
	iscLessThanThreshold = thresholdParameters.getIscLessThanThreshold();
	ffLessThanThreshold = thresholdParameters.getFfLessThanThreshold();
	rshuntLessThanThreshold = thresholdParameters.getRshuntLessThanThreshold();
	rseriesLessThanThreshold = thresholdParameters.getRseriesLessThanThreshold();
	modEffLessThanThreshold = thresholdParameters.getModEffLessThanThreshold();
	modTempLessThanThreshold = thresholdParameters.getModTempLessThanThreshold();
	ambientTempLessThanThreshold = thresholdParameters.getAmbientTempLessThanThreshold();
	createdBy = thresholdParameters.getCreatedBy();
	createdTime = thresholdParameters.getCreatedTime();
	modifiedBy = thresholdParameters.getModifiedBy();
	modifiedTime = thresholdParameters.getModifiedTime();
	isActive = thresholdParameters.getIsActive();
    }
}
