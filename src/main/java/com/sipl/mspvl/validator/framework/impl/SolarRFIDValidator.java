package com.sipl.mspvl.validator.framework.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.repositories.SunSimulatorRespository;
import com.sipl.mspvl.dao.service.sp.StoredProcedureService;
import com.sipl.mspvl.exception.SunSimualtorOfflineException;
import com.sipl.mspvl.facade.service.GradingUiFacadeService;
import com.sipl.mspvl.models.RfidModuleTransaction;
import com.sipl.mspvl.request.ModuleScanRequest;
import com.sipl.mspvl.validator.framework.IPreSunSimValidator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component(value = "SolarRFIDValidator")
public class SolarRFIDValidator implements IPreSunSimValidator {

	@Autowired
	private SunSimulatorRespository sunSimulatorRespository;

	@Autowired
	private StoredProcedureService storedProcedureService;
	
	@Autowired
	private GradingUiFacadeService gradingUiFacadeService;

	@Value("${msel.rfid.status}")
	private String rfidStatus;

	// To get Rfid details and check write status from third party table based on
	// Barcode Id
	@Override
	public String validate(ModuleScanRequest moduleScanRequest, String pMax) {
		log.info(" scanModuleSerialNumber :: validate : Start ");
				
		log.info("<<Start>> SolarRFIDValidator.validate : module serial number -> "
				+ moduleScanRequest.getModuleSerialNumber());
		StringBuilder rejectionRemark = new StringBuilder();
		final List<SunSimulator> sunSimulatorsList = (List<SunSimulator>) sunSimulatorRespository
				.getSunSimulatorsByModuleLineId(moduleScanRequest.getModuleLineId(), moduleScanRequest.getModuleLineName());
		log.info("Sun Simualtor list for module line: " + moduleScanRequest.getModuleLineId() + ", respone: "
				+ sunSimulatorsList);
		final List<String> listOfOfflineSunSimulators = new ArrayList<>();
		int count = 0;
		for (final SunSimulator sunSimulator : sunSimulatorsList) {
			count = count + 1;
			try {
				if (sunSimulator.isSunSimulatorOnline()) {
					log.info("Calling stored procedure with ModuleSerialNumber: "
							+ moduleScanRequest.getModuleSerialNumber() + ", SunSimulatorServerName: "
							+ sunSimulator.getServerName());
					// add check
					final RfidModuleTransaction rfidModuleTransaction = storedProcedureService
							.getRfidModuleTranscationForServer(moduleScanRequest.getModuleSerialNumber(),
									sunSimulator.getServerName());
					if (rfidModuleTransaction == null) {
						if (rejectionRemark.length() == 0) {
							rejectionRemark
									.append("Rfid Module Transaction Not Found in " + sunSimulator.getServerName());
						} else {
							rejectionRemark.append(" & " + sunSimulator.getServerName());
						}
						log.info("rfidModuleTransaction == null for loop number : " + count);
					} else if (rfidModuleTransaction.getWriteStatus() == null
							|| rfidModuleTransaction.getWriteStatus().equalsIgnoreCase(rfidStatus)) {
						log.info("Response from SP: " + rfidModuleTransaction.getPrimaryId() + "for count: " + count);
						if (rejectionRemark.length() == 0) {
							rejectionRemark.append(
									" Rfid Tag Is Not Mapped With This Serial Number " + sunSimulator.getServerName());
						} else {
							rejectionRemark.append(" & " + sunSimulator.getServerName());
						}
					} else if (rfidModuleTransaction.getPMax() == null
							|| !validatePmaxDetails(rfidModuleTransaction.getPMax(),pMax)) {
						if (rejectionRemark.length() == 0) {
							rejectionRemark.append("Invalid Pmax Value Coming from Sunsimulator " + pMax
									+ "\n Invalid Pmax Value Coming from RFID " + gradingUiFacadeService
											.convertSunSimulatorPmaxValueToTwoDecimal(rfidModuleTransaction.getPMax()));
						} else {
							rejectionRemark.append(" & " + sunSimulator.getServerName());
						}
					} else if (rfidModuleTransaction.getWriteStatus() != null
							&& rfidModuleTransaction.getWriteStatus().equalsIgnoreCase("yes")) {
						log.info("rfidModuleTransaction found for server : " + sunSimulator.getServerName() + "count: "
								+ count);
						return null;
					}
				} else {
					listOfOfflineSunSimulators.add(sunSimulator.getServerName());
					log.debug("Sun Simulator: " + sunSimulator.getServerName() + " is offline");
				}
			} catch (final SunSimualtorOfflineException ssoe) {
				listOfOfflineSunSimulators.add(sunSimulator.getServerName());
				log.error("Sun Simulator is offline: " + sunSimulator.getServerName());
			}
		}
		log.info("<<end>> rejectionRemark -> " + rejectionRemark);
		
		log.info(" scanModuleSerialNumber :: validate : End RESP ");
		
		return rejectionRemark.toString();
	}

	private boolean validatePmaxDetails(String rfidPmax, String sunSimulatorPmax) {
		log.info("<<start>> validatePmaxDetails  <<start>>");
		String rfidPmaxToOneDecimal = gradingUiFacadeService.convertSunSimulatorPmaxValueToTwoDecimal(rfidPmax);
		log.info("sunSimulatorPmax value {} ",sunSimulatorPmax);
		log.info("rfidPmaxToOneDecimal value {} ",rfidPmaxToOneDecimal);
		log.info("<<end>> validatePmaxDetails  <<end>>");
		return rfidPmaxToOneDecimal.equals(sunSimulatorPmax);
	}
}
