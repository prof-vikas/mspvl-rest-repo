package com.sipl.mspvl.dao.service.sp;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.repositories.SunSimulatorRespository;
import com.sipl.mspvl.dao.service.sp.model.DashboardTransaction;
import com.sipl.mspvl.dao.service.sp.response.DashboardTransactionApiResponse;
import com.sipl.mspvl.exception.SunSimualtorOfflineException;
import com.sipl.mspvl.models.RfidModuleTransaction;
import com.sipl.mspvl.models.SunSimulatorModuleTransaction;
import com.sipl.mspvl.response.RfidModuleTransactionApiResponse;
import com.sipl.mspvl.response.SunSimulatorModuleTransactionApiResponse;
import com.sipl.mspvl.response.TransactionSummaryApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class StoredProcedureService {
	@Autowired
	private RestTemplate restTemplate;

	@Value("${aspvl.sp.rest-service.url}")
	private String aspvlStoredProcedureRestServiceUrl;

	@Autowired
	private SunSimulatorRespository sunSimulatorRespository;

	public List<DashboardTransaction> getLatestTransactionFromDbAsPerCount(int count) {
		final String spRestUrl = aspvlStoredProcedureRestServiceUrl + "/dashboard/latest/" + count;
		log.info("Calling stored procedure rest service to latest transactions: " + spRestUrl);
		final DashboardTransactionApiResponse dashboardTransactionApiResponseFetchedBySp = restTemplate
				.getForObject(spRestUrl, DashboardTransactionApiResponse.class);
		log.info("Response from stored procedure service for latest transactions: "
				+ dashboardTransactionApiResponseFetchedBySp);

		if (!dashboardTransactionApiResponseFetchedBySp.isError()
				&& dashboardTransactionApiResponseFetchedBySp.getStatus() == HttpStatus.OK)
			return dashboardTransactionApiResponseFetchedBySp.getDashboardTransactions();
		return null;
	}

	public SunSimulatorModuleTransaction getModuleTranscationForServer(String moduleSerialNumber,
			String sunSimulatorServerName) throws SunSimualtorOfflineException {
		final String spRestUrl = aspvlStoredProcedureRestServiceUrl + "/scan/" + moduleSerialNumber + "/"
				+ sunSimulatorServerName;
		log.info("Calling stored procedure rest service: " + spRestUrl);
		final SunSimulatorModuleTransactionApiResponse sunSimulatorModuleTransactionApiResponseFetchedBySp = restTemplate
				.getForObject(spRestUrl, SunSimulatorModuleTransactionApiResponse.class);
		log.info("Response from stored procedure service: " + sunSimulatorModuleTransactionApiResponseFetchedBySp);
		try {
			if (!sunSimulatorModuleTransactionApiResponseFetchedBySp.isError()
					&& sunSimulatorModuleTransactionApiResponseFetchedBySp.getStatus() == HttpStatus.OK) {
				log.info("Response from stored procedure service: {}", sunSimulatorModuleTransactionApiResponseFetchedBySp);  
				return sunSimulatorModuleTransactionApiResponseFetchedBySp.getSunSimulatorModuleTransaction();
			}
			else if (sunSimulatorModuleTransactionApiResponseFetchedBySp.isError()
					&& sunSimulatorModuleTransactionApiResponseFetchedBySp.getStatus() != HttpStatus.OK) {
				log.error("Sun Simulator offline: {}", sunSimulatorServerName);  
				throw new SunSimualtorOfflineException("Sun Simulator offline: " + sunSimulatorServerName);
			}
			return null;
		}

		catch (RestClientException ve) {
			log.error("IPM API Not Reachable: {}", ve.getMessage());
			log.error("RestClientException occurred: {}", ve);
			return null;
		}
	}
//	public SunSimulatorModuleTransaction getModuleTranscationForServer(String moduleSerialNumber,  
//			String sunSimulatorServerName) throws SunSimualtorOfflineException,Exception {  
//		log.info("<<start>>getModuleTranscationForServer<<start>>");  
//		log.debug("getModuleTranscationForServer for moduleSerialNumber: {}, sunSimulatorServerName: {}", moduleSerialNumber, sunSimulatorServerName);  
//		try {  
//			final String spRestUrl = aspvlStoredProcedureRestServiceUrl + "/scan/" + moduleSerialNumber + "/"  
//					+ sunSimulatorServerName;  
//			log.info("Calling stored procedure rest service: {}", spRestUrl);  
//			final SunSimulatorModuleTransactionApiResponse sunSimulatorModuleTransactionApiResponseFetchedBySp = restTemplate  
//					.getForObject(spRestUrl, SunSimulatorModuleTransactionApiResponse.class);  
//			log.info("Response from stored procedure service: {}", sunSimulatorModuleTransactionApiResponseFetchedBySp);  
//
//			if (!sunSimulatorModuleTransactionApiResponseFetchedBySp.isError()  
//					&& sunSimulatorModuleTransactionApiResponseFetchedBySp.getStatus() == HttpStatus.OK) {  
//				log.info("Response from stored procedure service: {}", sunSimulatorModuleTransactionApiResponseFetchedBySp);  
//				return sunSimulatorModuleTransactionApiResponseFetchedBySp.getSunSimulatorModuleTransaction();  
//			} else if (sunSimulatorModuleTransactionApiResponseFetchedBySp.isError()  
//					&& sunSimulatorModuleTransactionApiResponseFetchedBySp.getStatus() != HttpStatus.OK) {  
//				log.error("Sun Simulator offline: {}", sunSimulatorServerName);  
//				throw new SunSimualtorOfflineException("Sun Simulator offline: " + sunSimulatorServerName);  
//			}  
//
//			log.info("Returning null response");  
//			return null;  
//		} catch (SunSimualtorOfflineException e) {  
//			log.error("SunSimualtorOfflineException: {} ", e.getMessage());  
//			log.error("SunSimualtorOfflineException occurred: {}", e);  
//			throw e;  
//		} catch (Exception e) {  
//			log.error("Exception: {}", e.getMessage());  
//			log.error("Exception occurred: {}", e);  
//			throw e;  
//		} finally {  
//			log.info("<<end>>getModuleTranscationForServer<<end>>");  
//		}  
//	}
	
	public Map<String, Integer> getTransactionSummary(int hours) {
		final List<SunSimulator> sunSimulators = (List<SunSimulator>) sunSimulatorRespository.findAll();
		final String spRestUrl = aspvlStoredProcedureRestServiceUrl + "/dashboard/summary/" + hours;
		log.info("Calling stored procedure rest service: " + spRestUrl);
		final TransactionSummaryApiResponse transactionSummaryApiResponse = restTemplate.getForObject(spRestUrl,
				TransactionSummaryApiResponse.class);
		log.info("Response from stored procedure service: " + transactionSummaryApiResponse);

		final Map<String, Integer> transactionsSummaryMap = transactionSummaryApiResponse.getTransactionsSummaryMap();

		sunSimulators.stream().forEach(sunSimulator -> {
			if (!transactionsSummaryMap.containsKey(sunSimulator.getName()))
				transactionsSummaryMap.put(sunSimulator.getName(), 0);
		});
		if (!transactionSummaryApiResponse.isError() && transactionSummaryApiResponse.getStatus() == HttpStatus.OK)
			return transactionSummaryApiResponse.getTransactionsSummaryMap();
		return null;
	}

	public RfidModuleTransaction getRfidModuleTranscationForServer(String moduleSerialNumber,
			String sunSimulatorServerName) throws SunSimualtorOfflineException {
		final String spRestUrl = aspvlStoredProcedureRestServiceUrl + "getRfidModuleStatus/" + moduleSerialNumber + "/"
				+ sunSimulatorServerName;
		log.info("Calling stored procedure rest service: " + spRestUrl);
		final RfidModuleTransactionApiResponse rfidModuleTransactionApiResponseFetchedBySp = restTemplate
				.getForObject(spRestUrl, RfidModuleTransactionApiResponse.class);
		log.info("Response from stored procedure service: " + rfidModuleTransactionApiResponseFetchedBySp);

		if (!rfidModuleTransactionApiResponseFetchedBySp.getError()
				&& rfidModuleTransactionApiResponseFetchedBySp.getStatus() == HttpStatus.OK) {
			return rfidModuleTransactionApiResponseFetchedBySp.getRfidModuleTransaction();
		}
		return null;
	}
}
