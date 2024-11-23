package com.sipl.mspvl.dao.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.repositories.SunSimulatorRespository;
import com.sipl.mspvl.dao.service.sp.StoredProcedureService;
import com.sipl.mspvl.exception.SunSimualtorOfflineException;
import com.sipl.mspvl.models.SunSimulatorModuleTransaction;
import com.sipl.mspvl.response.NetworkMonitorApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class NetworkMonitorControllerService {


	@Autowired
	private StoredProcedureService storedProcedureService;

	@Value("${Barcodeid}")
	private String Barcodeid;

	@Value("${LineId}")
	private int LineId;

	@Autowired
	private SunSimulatorRespository sunSimulatorRespository;

	public NetworkMonitorApiResponse getNetwork() {
		log.info(
				" <<start>> check for sun simulator <<start>>");
		log.info("Barcode from Application.properties", Barcodeid);

		final List<SunSimulator> sunSimulatorsList = (List<SunSimulator>) sunSimulatorRespository
				.getSunSimulatorsByModuleLineId(LineId);
		log.info("Sun Simulator list for module line: " + LineId + ", response: " + sunSimulatorsList);

		final List<SunSimulatorModuleTransaction> sunSimulatorModuleTransactionList = new ArrayList<>();
		final List<String> listOfOnlineSunSimulators = new ArrayList<>();
		final List<String> listOfOfflineSunSimulators = new ArrayList<>();

		for (final SunSimulator sunSimulator : sunSimulatorsList) {
			try {
				if (sunSimulator.isSunSimulatorOnline()) {
					log.info("Calling stored procedure with ModuleSerialNumber: " + Barcodeid
							+ "SunSimulatorServerName: " + sunSimulator.getServerName());
					final SunSimulatorModuleTransaction sunSimulatorModuleTransaction = storedProcedureService
							.getModuleTranscationForServer(Barcodeid, sunSimulator.getServerName());
					log.debug("Response from SP: {}", sunSimulatorModuleTransaction);

					if (null != sunSimulatorModuleTransaction) {
						sunSimulatorModuleTransaction.setSunSimulatorName(sunSimulator.getName());
						sunSimulatorModuleTransaction.setSunSimulatorId(sunSimulator.getId());
						sunSimulatorModuleTransactionList.add(sunSimulatorModuleTransaction);
						log.debug("Sun Simulator Module Transaction added to the list: {}",
								sunSimulatorModuleTransaction);
					}

					listOfOnlineSunSimulators.add(sunSimulator.getServerName());
				} else {
					listOfOfflineSunSimulators.add(sunSimulator.getServerName());
					log.debug("Sun Simulator: " + sunSimulator.getServerName() + " is offline");
				}
			} catch (final SunSimualtorOfflineException ssoe) {
				log.error("Sun Simulator is offline: {} " , ssoe);
				listOfOfflineSunSimulators.add(sunSimulator.getServerName());
				log.error("Sun Simulator is offline: " + sunSimulator.getServerName());
			}
			catch (final Exception ssoe) {
				log.error("Exception occured : {} " , ssoe);
				listOfOfflineSunSimulators.add(sunSimulator.getServerName());
				log.error("Sun Simulator is offline: " + sunSimulator.getServerName());
			}
		}

		String onlineSimulators = String.join(", ", listOfOnlineSunSimulators);
		String offlineSimulators = String.join(", ", listOfOfflineSunSimulators);
		String message = "Online Sun Simulators: " + (onlineSimulators.isEmpty() ? "None" : onlineSimulators) + ". "
				+ "Offline Sun Simulators: " + (offlineSimulators.isEmpty() ? "None" : offlineSimulators) + ".";
		HttpStatus status = listOfOfflineSunSimulators.isEmpty() ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT;

		return new NetworkMonitorApiResponse(message, status, !listOfOfflineSunSimulators.isEmpty());

	}
}
