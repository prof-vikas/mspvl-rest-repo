package com.sipl.mspvl.validator.framework.impl;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.entities.ThresholdParameterMasters;
import com.sipl.mspvl.dao.entities.Tolerance;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.repositories.ThresholdParameterMasterRepository;
import com.sipl.mspvl.dao.repositories.ToleranceRepository;
import com.sipl.mspvl.validator.framework.IPostSunSimValidator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component(value = "ModuleSpecificValidator")
public class ModuleSpecificValidator implements IPostSunSimValidator {
	
	@Value("${aspvl.threshold.VMPP}")
	private String vmp;

	@Value("${aspvl.threshold.IMPP}")
	private String imp;

	@Value("${aspvl.threshold.VOC}")
	private String voc;

	@Value("${aspvl.threshold.ISC}")
	private String isc;

	@Value("${aspvl.threshold.MODULEFF}")
	private String moduleEff;
	
	@Autowired
	private ThresholdParameterMasterRepository thresholdParameterMasterRepository;

	@Autowired
	private ToleranceRepository toleranceRepository;

	
	@Override
	public String validate(Transaction transactionToBeValidated) {
		StringBuilder rejectionRemark = new StringBuilder();
		log.info("<<start>>ModuleSpecificValidator.validate<<start>>");
		// log.info("Class Description is " +
		// transactionToBeValidated.getClassDescription());
		log.info("Class label is " + transactionToBeValidated.getClassLabel());
		Integer wattage = getWattageFromClassLabel(transactionToBeValidated.getClassLabel());
		log.debug("Wattage fetched from Sunsimulator is: " + wattage);
		String technology = getTechnologyFromClassLabel(transactionToBeValidated.getClassLabel());
		log.debug("technology fetched from Sunsimulator is: " + technology);
		String bin = getBinFromclassLabel(transactionToBeValidated.getClassLabel());
		log.debug("bin fetched from ClassLabel is: " + bin);
		transactionToBeValidated.setBin(bin);
		if (wattage == null) {
			rejectionRemark.append(
					"Invalid Class(wattage) fetched from sunsimulator: " + transactionToBeValidated.getClassLabel());
			transactionToBeValidated.setIsRejected(true);
		} else if (technology == null || technology.isEmpty()) {
			rejectionRemark
					.append("Invalid Class(technology) fetched from sunsimulator: " + transactionToBeValidated.getClassLabel());
			transactionToBeValidated.setIsRejected(true);
		} else if (bin == null || bin.isEmpty()) {
			rejectionRemark
					.append("Invalid Class(bin) fetched from sunsimulator: " + transactionToBeValidated.getClassLabel());
			transactionToBeValidated.setIsRejected(true);
		} else {
			List<ThresholdParameterMasters> thresholdValueFetchedBasedOnWattageAndTechnology = thresholdParameterMasterRepository
					.getActiveThresholdParameterValue(wattage, technology);
			if (thresholdValueFetchedBasedOnWattageAndTechnology != null
					&& thresholdValueFetchedBasedOnWattageAndTechnology.size() > 0) {
				transactionToBeValidated.setThresholdParameterMasters(thresholdValueFetchedBasedOnWattageAndTechnology);
				Tolerance getActiveToleranceFromDb = toleranceRepository.findActiveTolerance();
				transactionToBeValidated.setTolerance(getActiveToleranceFromDb);
				validateTransactionBasedOnToleranceAndMeanValue(thresholdValueFetchedBasedOnWattageAndTechnology,
						transactionToBeValidated, getActiveToleranceFromDb.getTolerance(), rejectionRemark);
			} else {
				rejectionRemark.append("Technology " + technology + " and wattage "
						+ wattage + " Not found in WattageAndTechnologyMaster");
				transactionToBeValidated.setIsRejected(true);
			}
			log.info("<<end>>ModuleSpecificValidator.validate<<end>>");
		}
		return rejectionRemark.toString();
	}

	private void validateTransactionBasedOnToleranceAndMeanValue(
			List<ThresholdParameterMasters> thresholdValueFetchedBasedOnWattageAndTechnology,
			Transaction transactionToBeValidated, float tolerance, StringBuilder rejectionRemark) {
		log.info("<<start>>validateTransactionBasedOnToleranceAndMeanValue<<start>>");
		for (ThresholdParameterMasters thresholdParameterMasters : thresholdValueFetchedBasedOnWattageAndTechnology) {
			if (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(vmp)
					&& thresholdParameterMasters.getIsEnabled()
					&& isRejected((transactionToBeValidated.getVoltPMax()), tolerance, thresholdParameterMasters)) {
				rejectionRemark.append(", Invalid VMP: " + transactionToBeValidated.getVoltPMax());
				transactionToBeValidated.setIsRejected(true);
			} else if (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(imp)
					&& thresholdParameterMasters.getIsEnabled()
					&& isRejected((transactionToBeValidated.getCurrentPMax()), tolerance, thresholdParameterMasters)) {
				rejectionRemark.append(", Invalid IMP: " + transactionToBeValidated.getCurrentPMax());
				transactionToBeValidated.setIsRejected(true);
			} else if (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(voc)
					&& thresholdParameterMasters.getIsEnabled()
					&& isRejected(transactionToBeValidated.getVoc(), tolerance, thresholdParameterMasters)) {
				rejectionRemark.append(", Invalid VOC: " + transactionToBeValidated.getVoc());
				transactionToBeValidated.setIsRejected(true);
			} else if (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(isc)
					&& thresholdParameterMasters.getIsEnabled()
					&& isRejected(transactionToBeValidated.getIsc(), tolerance, thresholdParameterMasters)) {
				rejectionRemark.append(", Invalid Isc: " + transactionToBeValidated.getIsc());
				transactionToBeValidated.setIsRejected(true);
			} else if (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(moduleEff)
					&& thresholdParameterMasters.getIsEnabled() && isRejected(
							transactionToBeValidated.getModuleEfficiency(), tolerance, thresholdParameterMasters)) {
				rejectionRemark.append(", Invalid ModuleEfficiency: " + transactionToBeValidated.getModuleEfficiency());
				transactionToBeValidated.setIsRejected(true);
				log.info("<<end>>validateTransactionBasedOnOldThresholdValues<<end>>");
			}
		}
	}

	private HashMap<String, Float> calculateLCLandUCLValue(float tolerance,
			ThresholdParameterMasters thresholdParameterMasters) {

		float valueToCalculate = thresholdParameterMasters.getValue();

//		if (thresholdParameterMasters.getKeyElement().equals(moduleEff)) {
//			valueToCalculate = thresholdParameterMasters.getValue() / 100;//
//		}

		log.debug("Threshold value " + valueToCalculate);
		HashMap<String, Float> thresholdvalues = new HashMap<String, Float>();
		Float lclValueBasedOnMeanValue = null;
		if (!thresholdParameterMasters.getKeyElement().equals(moduleEff)) {
			lclValueBasedOnMeanValue = valueToCalculate - ((tolerance / 100) * valueToCalculate);
		} else {
			lclValueBasedOnMeanValue = valueToCalculate;//0.2084
		}
		// lclValueBasedOnMeanValue =
		// Float.parseFloat(df.format(lclValueBasedOnMeanValue));

		Float uclValueBasedOnMeanValue = valueToCalculate + ((tolerance / 100) * valueToCalculate);
		// uclValueBasedOnMeanValue =
		// Float.parseFloat(df.format(uclValueBasedOnMeanValue));
		thresholdvalues.put("lclValueBasedOnMeanValue", lclValueBasedOnMeanValue);
		thresholdvalues.put("uclValueBasedOnMeanValue", uclValueBasedOnMeanValue);
		return thresholdvalues;
	}

	private boolean isRejected(String thresholdElement, float tolerance,
			ThresholdParameterMasters thresholdParameterMasters) {
		log.info("<<start>>isRejected<<start>>");
		boolean isRejected = false;
		HashMap<String, Float> getThresholdvalues = calculateLCLandUCLValue(tolerance, thresholdParameterMasters);
		float lclValueBasedOnMeanValue = getThresholdvalues.get("lclValueBasedOnMeanValue");
		log.debug("LCL value  is " + lclValueBasedOnMeanValue);
		float uclValueBasedOnMeanValue = getThresholdvalues.get("uclValueBasedOnMeanValue");
		log.debug("UCL value  is " + uclValueBasedOnMeanValue);
		Float valueFromSunsimulator = Float.parseFloat(thresholdElement);
		if (valueFromSunsimulator < lclValueBasedOnMeanValue || valueFromSunsimulator > uclValueBasedOnMeanValue)
			isRejected = true;
		log.debug("isRejected--> " + isRejected);
		log.info("<<end>>isRejected<<end>>");
		return isRejected;
	}
	

	private Integer getWattageFromClassLabel(String classLabel) {
		log.info("<<start>>getWattageFromClassLabel<<start>>");
		log.info(" Class Label is " + classLabel);

		try {
			classLabel = classLabel.trim();
			if (classLabel.contains("W") && Character.isDigit(classLabel.charAt(0))) {
				int poistionOfW = classLabel.indexOf("W");
				classLabel = classLabel.substring(0, poistionOfW);
				return Integer.parseInt(classLabel);
			}
		} catch (Exception e) {
			log.error(" Exception In getWattageFromClassLabel ", e);
		}
		log.info("<<end>>getWattageFromClassLabel<<end>>");
		return null;
	}

	private String getTechnologyFromClassLabel(String classLabel) {
		log.info("<<start>>getTechnologyFromClassLabel<<start>>");
		log.info(" ClassLabel is " + classLabel);
		try {
			classLabel = classLabel.trim();
			if (classLabel != null && !classLabel.isEmpty() && classLabel.contains(" ")) {
				classLabel = classLabel.trim();
				String[] splitData = classLabel.split(" ", 2);
				String technology = splitData[1];
				return technology;
			}
		} catch (Exception e) {
			log.error(" Exception In getTechnologyFromClassLabel ", e);
		}
		log.info("<<end>>getTechnologyFromClassLabel<<end>>");
		return null;
	}

	public String getBinFromclassLabel(String classLabel) {
		log.info("<<start>>getBinFromclassLabel<<start>>");
		log.info(" ClassLabel is " + classLabel);
		try {
			classLabel = classLabel.trim();
			if (classLabel != null && !classLabel.isEmpty() && classLabel.contains("W")) {
				classLabel = classLabel.trim();
				int poistionOfW = classLabel.indexOf("W");
				int poistionOfSpace = classLabel.indexOf(" ");
				String bin = classLabel.substring(poistionOfW + 1, poistionOfSpace);
				return bin;
			}
		} catch (Exception e) {
			log.error(" Exception In getBinFromclassLabel ", e);
		}
		log.info("<<end>>getBinFromclassLabel<<end>>");
		return null;
	}
}
