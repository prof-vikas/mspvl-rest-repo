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

	private HashMap<String, Float> calculateLCLandUCLBasedOnPercentage(
			GlobalThresholdParameterMaster globalThresholdParameterMaster) {
		log.info("<<start>>calculateLCLandUCLBasedOnPercentage<<start>>");
		float valueToCalculate = globalThresholdParameterMaster.getValue();
		log.debug("GlobalThreshold value " + valueToCalculate);

		float tolerance = globalThresholdParameterMaster.getTolerance();
		log.debug("tolerance value " + tolerance);

		HashMap<String, Float> globalThresholdvalues = new HashMap<String, Float>();
		Float lclValue = valueToCalculate - ((tolerance / 100) * valueToCalculate);
		Float uclValue = valueToCalculate + ((tolerance / 100) * valueToCalculate);
		globalThresholdvalues.put("lcl", lclValue);
		globalThresholdvalues.put("ucl", uclValue);
		log.info("<<end>>calculateLCLandUCLBasedOnPercentage<<end>>");
		return globalThresholdvalues;
	}

	private HashMap<String, Float> calculateLCLandUCLBasedOnAbsoluteValue(
			GlobalThresholdParameterMaster globalThresholdParameterMaster) {
		log.info("<<start>>calculateLCLandUCLBasedOnAbsoluteValue<<start>>");
		float valueToCalculate = globalThresholdParameterMaster.getValue();
		log.debug("GlobalThreshold value " + valueToCalculate);

		float tolerance = globalThresholdParameterMaster.getTolerance();
		log.debug("tolerance value " + tolerance);

		HashMap<String, Float> globalThresholdvalues = new HashMap<String, Float>();
		Float lclValue = valueToCalculate - tolerance;
		Float uclValue = valueToCalculate + tolerance;
		globalThresholdvalues.put("lcl", lclValue);
		globalThresholdvalues.put("ucl", uclValue);
		log.info("<<end>>calculateLCLandUCLBasedOnAbsoluteValue<<end>>");
		return globalThresholdvalues;
	}

	private boolean isRejected(String globalThresholdParameterValue,
			GlobalThresholdParameterMaster globalThresholdParameterMaster) {
		log.info("<<start>>SystemThresholdWithToleranceValidator.isRejected<<start>>");
		boolean isRejected  = false;
		HashMap<String, Float> getGlobalThresholdvalues = new HashMap<String, Float>();
		if (globalThresholdParameterMaster.getToleranceUnit().equalsIgnoreCase(toleranceUnit_V)) {
			getGlobalThresholdvalues = calculateLCLandUCLBasedOnAbsoluteValue(globalThresholdParameterMaster);
		} else if (globalThresholdParameterMaster.getToleranceUnit().equalsIgnoreCase(toleranceUnit_P)) {
			getGlobalThresholdvalues = calculateLCLandUCLBasedOnPercentage(globalThresholdParameterMaster);
		}
		float lclValue = getGlobalThresholdvalues.get("lcl");
		log.debug("LCL value  is " + lclValue);
		float uclValue = getGlobalThresholdvalues.get("ucl");
		log.debug("UCL value  is " + uclValue);
		Float valueFromSunsimulator = Float.parseFloat(globalThresholdParameterValue);
		if (valueFromSunsimulator < lclValue || valueFromSunsimulator > uclValue)
			isRejected  = true;
		log.debug("isRejected--> " + isRejected );
		log.info("<<end>>SystemThresholdWithToleranceValidator.isRejected<<end>>");
		return isRejected;
	}
}
