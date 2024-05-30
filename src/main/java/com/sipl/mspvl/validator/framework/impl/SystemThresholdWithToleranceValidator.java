package com.sipl.mspvl.validator.framework.impl;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.entities.GlobalThresholdParameterMaster;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.repositories.GlobalThresholdParameterRepository;
import com.sipl.mspvl.validator.framework.IPostSunSimValidator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component(value = "SystemThresholdWithToleranceValidator")
public class SystemThresholdWithToleranceValidator implements IPostSunSimValidator {

	@Autowired
	GlobalThresholdParameterRepository globalThresholdParameterRepository;

	@Value("${aspvl.globalthreshold.irradiance}")
	private String irradiance;

	@Value("${aspvl.toleranceunit.absolutevalue}")
	private String toleranceUnit_V;

	@Value("${aspvl.toleranceunit.percentage}")
	private String toleranceUnit_P;

	public String validate(Transaction transactionToBeValidated) {
		log.info("<<start>>SystemThresholdWithToleranceValidator.validate<<start>>");
		StringBuilder rejectionRemark = new StringBuilder();
		List<GlobalThresholdParameterMaster> listOfGlobalThresholdParameterMaster = globalThresholdParameterRepository
				.findAllActiveGlobalThresholdValue();
		for (GlobalThresholdParameterMaster globalThresholdParameterMaster : listOfGlobalThresholdParameterMaster) {
			if (globalThresholdParameterMaster.getKey().equalsIgnoreCase(irradiance)
					&& globalThresholdParameterMaster.getIsEnabled()
					&& isRejected(transactionToBeValidated.getIrradiance(), globalThresholdParameterMaster)) {
				rejectionRemark.append(", Invaild Irradiance: " + transactionToBeValidated.getIrradiance());
				transactionToBeValidated.setIsRejected(true);
			}
		}
		log.info("<<end>>SystemThresholdWithToleranceValidator.validate<<end>>");
		return rejectionRemark.toString();
	}

	private HashMap<String, Float> calculateLCLandUCLBasedOnPercentage(GlobalThresholdParameterMaster globalThresholdParameterMaster) {
	    log.info("<<start>>calculateLCLandUCLBasedOnPercentage<<start>>");
	    float valueToCalculate = globalThresholdParameterMaster.getValue();
	    log.debug("GlobalThreshold value " + valueToCalculate);

	    float tolerance = globalThresholdParameterMaster.getTolerance();
	    log.debug("tolerance value " + tolerance);

	    float percentage = tolerance / 100;
	    float lclValue = valueToCalculate - (percentage * valueToCalculate);
	    float uclValue = valueToCalculate + (percentage * valueToCalculate);

	    HashMap<String, Float> globalThresholdValues = new HashMap<>();
	    globalThresholdValues.put("lcl", lclValue);
	    globalThresholdValues.put("ucl", uclValue);

	    log.info("<<end>>calculateLCLandUCLBasedOnPercentage<<end>>");
	    return globalThresholdValues;
	}

	private HashMap<String, Float> calculateLCLandUCLBasedOnAbsoluteValue(GlobalThresholdParameterMaster globalThresholdParameterMaster) {
	    log.info("<<start>>calculateLCLandUCLBasedOnAbsoluteValue<<start>>");
	    float valueToCalculate = globalThresholdParameterMaster.getValue();
	    log.debug("GlobalThreshold value " + valueToCalculate);

	    float tolerance = globalThresholdParameterMaster.getTolerance();
	    log.debug("tolerance value " + tolerance);

	    float lclValue = valueToCalculate - tolerance;
	    float uclValue = valueToCalculate + tolerance;

	    HashMap<String, Float> globalThresholdValues = new HashMap<>();
	    globalThresholdValues.put("lcl", lclValue);
	    globalThresholdValues.put("ucl", uclValue);

	    log.info("<<end>>calculateLCLandUCLBasedOnAbsoluteValue<<end>>");
	    return globalThresholdValues;
	}

	private boolean isRejected(String globalThresholdParameterValue, GlobalThresholdParameterMaster globalThresholdParameterMaster) {
	    log.info("<<start>>SystemThresholdWithToleranceValidator.isRejected<<start>>");

	    HashMap<String, Float> globalThresholdValues;
	    if (globalThresholdParameterMaster.getToleranceUnit().equalsIgnoreCase(toleranceUnit_V)) {
	        globalThresholdValues = calculateLCLandUCLBasedOnAbsoluteValue(globalThresholdParameterMaster);
	    } else if (globalThresholdParameterMaster.getToleranceUnit().equalsIgnoreCase(toleranceUnit_P)) {
	        globalThresholdValues = calculateLCLandUCLBasedOnPercentage(globalThresholdParameterMaster);
	    } else {
	        throw new IllegalArgumentException("Invalid tolerance unit: " + globalThresholdParameterMaster.getToleranceUnit());
	    }

	    float lclValue = globalThresholdValues.get("lcl");
	    log.debug("LCL value is " + lclValue);
	    float uclValue = globalThresholdValues.get("ucl");
	    log.debug("UCL value is " + uclValue);

	    float valueFromSunSimulator = Float.parseFloat(globalThresholdParameterValue);
	    boolean isRejected = valueFromSunSimulator < lclValue || valueFromSunSimulator > uclValue;
	    
	    log.debug("isRejected --> " + isRejected);
	    log.info("<<end>> SystemThresholdWithToleranceValidator.isRejected<<end>>");
	    return isRejected;
	}
}
