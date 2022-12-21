package com.sipl.mspvl.validator.framework.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.config.ThresholdParamtersConfig;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.validator.framework.IPostSunSimValidator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component(value="ThresholdLegacyValidator")
public class ThresholdLegacyValidator implements IPostSunSimValidator {
	
	@Autowired
	private ThresholdParamtersConfig thresholdParamtersConfig;

	public String validate(Transaction transactionToBeValidated) {
		StringBuilder rejectionRemark = new StringBuilder();

		log.info("<<start>>ThresholdLegacyValidator.validate<<start>>");

		log.debug("thresholdParamtersConfig.getFf() " + thresholdParamtersConfig.getFf());
		log.debug("transactionToBeValidated.getFf() " + transactionToBeValidated.getFf());
		log.debug("thresholdParamtersConfig.getFfLessThanThreshold() "
				+ thresholdParamtersConfig.getFfLessThanThreshold());

		log.debug("thresholdParamtersConfig.getRshunt() " + thresholdParamtersConfig.getRshunt());
		log.debug("transactionToBeValidated.getRshunt() " + transactionToBeValidated.getRshunt());
		log.debug("thresholdParamtersConfig.getRshuntLessThanThreshold() "
				+ thresholdParamtersConfig.getRshuntLessThanThreshold());

		log.debug("thresholdParamtersConfig.getRserie() " + thresholdParamtersConfig.getRseries());
		log.debug("transactionToBeValidated.getRserie() " + transactionToBeValidated.getRserie());
		log.debug("thresholdParamtersConfig.getRseriesLessThanThreshold() "
				+ thresholdParamtersConfig.getRseriesLessThanThreshold());

		log.debug("thresholdParamtersConfig.getModTemp() " + thresholdParamtersConfig.getModTemp());
		log.debug("transactionToBeValidated.getModTemp() " + transactionToBeValidated.getModTemp());
		log.debug("thresholdParamtersConfig.getModTempLessThanThreshold() "
				+ thresholdParamtersConfig.getModTempLessThanThreshold());

		log.debug("thresholdParamtersConfig.getAmbientTemp() " + thresholdParamtersConfig.getAmbientTemp());
		log.debug("transactionToBeValidated.getAmbientTemp() " + transactionToBeValidated.getAmbientTemp());
		log.debug("thresholdParamtersConfig.getAmbientTempLessThanThreshold() "
				+ thresholdParamtersConfig.getAmbientTempLessThanThreshold());

		if (!isThresholdParameterValid(thresholdParamtersConfig.getFf(),
				thresholdParamtersConfig.getFfLessThanThreshold(), transactionToBeValidated.getFf())) {
			log.debug("In method getFf");
			rejectionRemark.append(", Invalid FF: " + transactionToBeValidated.getFf());
			transactionToBeValidated.setIsRejected(true);
		}

		if (!isThresholdParameterValid(thresholdParamtersConfig.getRshunt(),
				thresholdParamtersConfig.getRshuntLessThanThreshold(), transactionToBeValidated.getRshunt())) {
			log.debug("In method getRshunt");
			rejectionRemark.append(", Invalid Rshunt: " + transactionToBeValidated.getRshunt());
			transactionToBeValidated.setIsRejected(true);
		}

		if (!isThresholdParameterValid(thresholdParamtersConfig.getRseries(),
				thresholdParamtersConfig.getRseriesLessThanThreshold(), transactionToBeValidated.getRserie())) {
			log.debug("In method getRseries");
			rejectionRemark.append(", Invalid Rseries: " + transactionToBeValidated.getRserie());
			transactionToBeValidated.setIsRejected(true);
		}

		if (!isThresholdParameterValid(thresholdParamtersConfig.getModTemp(),
				thresholdParamtersConfig.getModTempLessThanThreshold(), transactionToBeValidated.getModTemp())) {
			log.debug("In method getModTemp");
			rejectionRemark.append(", Invalid ModTemp: " + transactionToBeValidated.getModTemp());
			transactionToBeValidated.setIsRejected(true);
		}

		if (!isThresholdParameterValid(thresholdParamtersConfig.getAmbientTemp(),
				thresholdParamtersConfig.getAmbientTempLessThanThreshold(),
				transactionToBeValidated.getAmbientTemp())) {
			log.debug("In method getAmbientTemp");
			rejectionRemark.append(", Invalid AmbientTemp: " + transactionToBeValidated.getAmbientTemp());
			transactionToBeValidated.setIsRejected(true);
		}
		log.info("<<end>>ThresholdLegacyValidator.validate<<end>>");
		return rejectionRemark.toString();
		
	}
	
	private boolean isThresholdParameterValid(float parameterThreshold, boolean shouldParamterBeLessThanThreshold,
			String parameterStringFromTransaction) {
		log.info("<<start>>In method isThresholdParameterValid<<start>>");
		try {
			if (parameterStringFromTransaction != null && !parameterStringFromTransaction.isEmpty()) {
				final float transactionParmaeterCastedToFloat = Float.valueOf(parameterStringFromTransaction);
				return shouldParamterBeLessThanThreshold ? transactionParmaeterCastedToFloat < parameterThreshold
						: transactionParmaeterCastedToFloat >= parameterThreshold;
			}
		} catch (final Exception e) {
			log.error("Exception in isThresholdParameterValid: ", e);
		}
		return false;
	}
	
}