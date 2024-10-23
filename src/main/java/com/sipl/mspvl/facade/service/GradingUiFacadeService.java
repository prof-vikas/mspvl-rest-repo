package com.sipl.mspvl.facade.service;

import java.io.File;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.sipl.mspvl.config.ThresholdParamtersConfig;
import com.sipl.mspvl.dao.entities.AuditEntity;
import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dao.entities.Grade;
import com.sipl.mspvl.dao.entities.RfidModuleStatus;
import com.sipl.mspvl.dao.entities.SAPInterface;
import com.sipl.mspvl.dao.entities.SAPInterfaceErrorLogEntity;
import com.sipl.mspvl.dao.entities.SAPStatus;
import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.entities.SunSimulatorErrorLogs;
import com.sipl.mspvl.dao.entities.SunSimulatorInterface;
import com.sipl.mspvl.dao.entities.ThresholdParameter;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.entities.VisualDefectCode;
import com.sipl.mspvl.dao.repositories.GlobalThresholdParameterRepository;
import com.sipl.mspvl.dao.repositories.GradeRespository;
import com.sipl.mspvl.dao.repositories.RfidModuleStatusRepository;
import com.sipl.mspvl.dao.repositories.SAPInterfaceErrorLogEntityRepository;
import com.sipl.mspvl.dao.repositories.SAPInterfaceRepository;
import com.sipl.mspvl.dao.repositories.SapStatusRepository;
import com.sipl.mspvl.dao.repositories.SunSimulatorErrorLogsRepositroy;
import com.sipl.mspvl.dao.repositories.SunSimulatorInterfaceRepository;
import com.sipl.mspvl.dao.repositories.SunSimulatorRespository;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.dao.service.sp.StoredProcedureService;
import com.sipl.mspvl.dtos.TransactionDto;
import com.sipl.mspvl.dtos.TransactionForBarcodeScanPage;
import com.sipl.mspvl.enums.ErrorStatusCodes;
import com.sipl.mspvl.enums.ModeOfTransaction;
import com.sipl.mspvl.enums.RequestStatus;
import com.sipl.mspvl.exception.SunSimualtorOfflineException;
import com.sipl.mspvl.mappers.ModuleScanResponseMapper;
import com.sipl.mspvl.mappers.TransactionMapper;
import com.sipl.mspvl.models.SunSimulatorModuleTransaction;
import com.sipl.mspvl.request.GradingSubmitRequest;
import com.sipl.mspvl.request.ModuleScanRequest;
import com.sipl.mspvl.response.GradingSubmitApiResponse;
import com.sipl.mspvl.response.InterfaceApiResponse;
import com.sipl.mspvl.response.ModuleScanApiResponse;
import com.sipl.mspvl.response.ModuleScanResponse;
import com.sipl.mspvl.response.SAPApiResponse;
import com.sipl.mspvl.response.TransactionApiResponse;
import com.sipl.mspvl.response.TransactionForBarcodeScanPageApiResponse;
import com.sipl.mspvl.response.TransactionPageApiResponse;
import com.sipl.mspvl.utilites.AsyncProcessor;
import com.sipl.mspvl.utilites.ConversionUtil;
import com.sipl.mspvl.utilites.ValidationUtils;
import com.sipl.mspvl.validator.framework.IPostSunSimValidator;
import com.sipl.mspvl.validator.framework.IPreSunSimValidator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class GradingUiFacadeService {
	private static DecimalFormat df = new DecimalFormat("0.0");

	@Autowired
	private RfidModuleStatusRepository rfidModuleStatusRepository;

	@Autowired
	private SunSimulatorRespository sunSimulatorRespository;

	@Autowired
	private TransactionRespository transactionRespository;

	@Autowired
	private GradeRespository gradeRespository;

	@Autowired
	private ModuleScanResponseMapper moduleScanResponseMapper;

	@Autowired
	private TransactionMapper transactionMapper;

	@Autowired
	private StoredProcedureService storedProcedureService;

	@Autowired
	private ThresholdParamtersConfig thresholdParamtersConfig;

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

	@Value("${rfid.flag}")
	private boolean rfid_flag;

	@Value("${test.mock.api}")
	private boolean mockApi;

	@Value("${isTechnologyWattageThresholdFlag}")
	private boolean isTechnologyWattageThresholdFlag;

	@Value("${SAPUrl}")
	private String SAPUrl;
	@Autowired
	RestTemplate restTemplate;

	@Autowired
	@Qualifier("SolarRFIDValidator")
	private IPreSunSimValidator solarRFIDValidator;

	@Autowired
	@Qualifier("ModuleSpecificValidator")
	private IPostSunSimValidator moduleSpecificValidator;

	@Autowired
	@Qualifier("ThresholdLegacyValidator")
	private IPostSunSimValidator thresholdLegacyValidator;

	@Autowired
	@Qualifier("SystemThresholdWithToleranceValidator")
	private IPostSunSimValidator systemThresholdWithToleranceValidator;

	@Autowired
	private GlobalThresholdParameterRepository globalThresholdParameterRepository;

	@Value("${folder.path}")
	private String baseFolder;

	@Value("${SAPUsername}")
	private String SAPUsername;

	@Value("${SAPPassword}")
	private String SAPPassword;

	@Autowired
	private SapStatusRepository sapStatusRepository;

	@Autowired
	AsyncProcessor asyncProcessor;

	@Value("${aspvl.sp.rest-service.url}")
	private String spresponse;

	@Autowired
	private ConversionUtil conversionUtil;

	@Autowired
	private ValidationUtils validationUtils;

	@Autowired
	private SAPInterfaceRepository sapInterfaceRepository;

	@Autowired
	private SunSimulatorInterfaceRepository sunSimulatorInterfaceRepository;

	@Autowired
	private SunSimulatorErrorLogsRepositroy sunSimulatorErrorLogsRepositroy;
	@Autowired
	private SAPInterfaceErrorLogEntityRepository interfaceErrorLogEntityRepository;

	private Optional<SunSimulatorModuleTransaction> fetchLatestSunSimulatorTransactionForBarcode(
			ModuleScanRequest moduleScanRequest) throws SunSimualtorOfflineException {
		log.info("<<start>>fetchLatestSunSimulatorTransactionforBarcode<<start>>");
		log.debug("fetchLatestSunSimulatorTransactionforBarcode for scan request: : " + moduleScanRequest);
		List<SunSimulator> sunSimulatorsList = (List<SunSimulator>) this.sunSimulatorRespository
				.getSunSimulatorsByModuleLineId(moduleScanRequest.getModuleLineId().intValue(),
						moduleScanRequest.getModuleLineName());
		log.info("Sun Simualtor list for module line: " + moduleScanRequest.getModuleLineId() + ", respone: "
				+ sunSimulatorsList);
		List<SunSimulatorModuleTransaction> sunSimulatorModuleTransactionList = new ArrayList<>();
		List<String> listOfOfflineSunSimulators = new ArrayList<>();
		SunSimulatorInterface sunSimulatorInterface = new SunSimulatorInterface();
		SunSimulatorErrorLogs errorLogEntity = new SunSimulatorErrorLogs();
		log.info("Registering Interface Information");
		log.info("Validating Request Dto");
		validationUtils.validateDto(moduleScanRequest);
		log.info("Getting Sun Simulator Details from SP");

		for (SunSimulator sunSimulator : sunSimulatorsList) {
			try {
				if (sunSimulator.isSunSimulatorOnline()) {
					log.info("Calling stored procedure with ModuleSerialNumber: "
							+ moduleScanRequest.getModuleSerialNumber() + ", SunSimulatorServerName: "
							+ sunSimulator.getServerName());
					final String spRestUrl = spresponse + "/scan/" + moduleScanRequest.getModuleSerialNumber() + "/"
							+ sunSimulator.getServerName();
					SunSimulatorModuleTransaction sunSimulatorModuleTransaction = storedProcedureService
							.getModuleTranscationForServer(moduleScanRequest.getModuleSerialNumber(),
									sunSimulator.getServerName());
					sunSimulatorInterface.setRequestUrl(spRestUrl);
					sunSimulatorInterface.setRequestId(generateRequestId("SE"));
					sunSimulatorInterface.setRequestObject(conversionUtil.getObjectAsJsonString(moduleScanRequest));
					sunSimulatorInterface = registerInterfaceInformation(sunSimulatorInterface);
					log.info("Response from SP: " + sunSimulatorModuleTransaction);
					if (null != sunSimulatorModuleTransaction) {
						sunSimulatorModuleTransaction.setSunSimulatorName(sunSimulator.getName());
						sunSimulatorModuleTransaction.setSunSimulatorId(sunSimulator.getId().intValue());
						sunSimulatorModuleTransactionList.add(sunSimulatorModuleTransaction);
						log.info(
								"Sun Simulator Module Transaction added to the list: " + sunSimulatorModuleTransaction);
						sunSimulatorInterface
								.setResponseObject(conversionUtil.getObjectAsJsonString(sunSimulatorModuleTransaction));
						sunSimulatorInterface.setResponseTimestamp(LocalDateTime.now());
						sunSimulatorInterface.setStatus(RequestStatus.SUCCESSFUL);
					} else {
						sunSimulatorInterface
								.setResponseObject(conversionUtil.getObjectAsJsonString(sunSimulatorModuleTransaction));
						sunSimulatorInterface.setResponseTimestamp(LocalDateTime.now());
						sunSimulatorInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);
					}
					sunSimulatorInterfaceRepository.save(sunSimulatorInterface);
				} else {
					listOfOfflineSunSimulators.add(sunSimulator.getName());
					log.debug("Sun Simulator: " + sunSimulator.getName() + " is offline");
				}
				// continue;
			} catch (ConstraintViolationException cve) {
				log.error("Validation error: {}", cve.getMessage());
				log.error("ConstraintViolationException occurred: {}", cve);
				handleException(sunSimulatorInterface, errorLogEntity, cve, HttpStatus.EXPECTATION_FAILED,
						ErrorStatusCodes.VALIDATION_ERROR);
				sunSimulatorInterface.setResponseTimestamp(LocalDateTime.now());
				sunSimulatorInterface.setStatus(RequestStatus.SEND_FAILED);
				sunSimulatorInterfaceRepository.save(sunSimulatorInterface);
				return Optional.empty();
			} catch (DataIntegrityViolationException dive) {
				log.error("Data integrity violation: {}", dive.getMessage());
				log.error("DataIntegrityViolationException occurred: {}", dive);
				handleException(sunSimulatorInterface, errorLogEntity, dive, HttpStatus.INTERNAL_SERVER_ERROR,
						ErrorStatusCodes.UNIQUE_KEY_ERROR);
				sunSimulatorInterface.setRequestId(null);
				sunSimulatorInterface.setResponseTimestamp(LocalDateTime.now());
				sunSimulatorInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);
				sunSimulatorInterfaceRepository.save(sunSimulatorInterface);
				return Optional.empty();
			} catch (RestClientException ve) {
				log.error("SP API Not Reachable: {}", ve.getMessage());
				log.error("RestClientException occurred: {}", ve);
				handleException(sunSimulatorInterface, errorLogEntity, ve, HttpStatus.SERVICE_UNAVAILABLE,
						ErrorStatusCodes.SERVICE_NOT_AVIALABLE);
				sunSimulatorInterface.setResponseTimestamp(LocalDateTime.now());
				sunSimulatorInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);
				sunSimulatorInterfaceRepository.save(sunSimulatorInterface);
				return Optional.empty();
			} catch (SunSimualtorOfflineException ssoe) {
				listOfOfflineSunSimulators.add(sunSimulator.getName());
				log.error("Sun Simulator is offline: " + sunSimulator.getName());
			}
		}

		if (listOfOfflineSunSimulators.size() > 1)
			throw new SunSimualtorOfflineException("Sun Simulators " + (String) listOfOfflineSunSimulators.get(0)
					+ " and " + (String) listOfOfflineSunSimulators.get(1) + " are both offline");
		if (listOfOfflineSunSimulators.size() == 1)
			throw new SunSimualtorOfflineException(
					"Sun Simulator " + (String) listOfOfflineSunSimulators.get(0) + " is offline");

		if (sunSimulatorModuleTransactionList.isEmpty()) {
			log.info("No transactions found for this module serial number. Saving only the ModuleSerialNumber.");
			SunSimulatorModuleTransaction offlineTransaction = new SunSimulatorModuleTransaction();
			offlineTransaction.setBarcode(moduleScanRequest.getModuleSerialNumber());
			offlineTransaction.setRemark("No transactions found in any Sun Simulator");
			sunSimulatorModuleTransactionList.add(offlineTransaction);
		}

		Optional<SunSimulatorModuleTransaction> latestSunSimualtorTransaction = sunSimulatorModuleTransactionList
				.stream().max(Comparator.comparing(SunSimulatorModuleTransaction::getCreationTime,
						Comparator.nullsLast(Comparator.naturalOrder())));

		log.debug("Latest sun simulator transaction (optional): " + latestSunSimualtorTransaction);
		return latestSunSimualtorTransaction;

	}

	private SunSimulatorInterface registerInterfaceInformation(SunSimulatorInterface sunSimulatorInterface) {
		log.info("Registering Interface Information");
		sunSimulatorInterface.setStatus(RequestStatus.REQUEST_RECEIVED);
		sunSimulatorInterface.setClassName(this.getClass().getSimpleName());
		setAuditFields(sunSimulatorInterface);
		return sunSimulatorInterfaceRepository.save(sunSimulatorInterface);
	}

	private void setAuditFields(SunSimulatorInterface sunSimulatorInterface) {
		AuditEntity auditEntity = new AuditEntity();
		setAuditFields(auditEntity);
		sunSimulatorInterface.setAuditEntity(auditEntity);
	}

	private void setAuditFields(AuditEntity auditEntity) {
		int currentUserId = 1;
		LocalDateTime now = LocalDateTime.now();
		if (auditEntity.getCreatedTime() == null) {
			auditEntity.setCreatedBy(currentUserId);
			auditEntity.setCreatedTime(now);
		}
		auditEntity.setModifiedBy(currentUserId);
		auditEntity.setModifiedTime(now);
	}

	private String generateRequestId(String initials) {
		Random random = new Random();
		int number = random.nextInt(9000000) + 1000000;
		return initials + number;
	}

	public void logError(SunSimulatorErrorLogs errorLogEntity, String requestId, Exception e,
			ErrorStatusCodes errorCode) {
		log.info("Logging Error");
		errorLogEntity.setMessage(e.getMessage());
		errorLogEntity.setRequestId(requestId);
		errorLogEntity.setStackTrace(conversionUtil.convertStackTraceAsString(e));
		errorLogEntity.setErrorStatusCode(errorCode);
		errorLogEntity.setClassName(this.getClass().getSimpleName());
		setAuditFields(errorLogEntity);
		sunSimulatorErrorLogsRepositroy.save(errorLogEntity);
	}

	private void setAuditFields(SunSimulatorErrorLogs errorLogEntity) {
		AuditEntity auditEntity = new AuditEntity();
		setAuditFields(auditEntity);
		errorLogEntity.setAuditEntity(auditEntity);
	}

	private InterfaceApiResponse handleException(SunSimulatorInterface simulatorInterface,
			SunSimulatorErrorLogs errorLogEntity, Exception ex, HttpStatus statusCode, ErrorStatusCodes errorCode) {
		log.info("Handling Exception");
		InterfaceApiResponse interfaceApiResponse = new InterfaceApiResponse(statusCode, ex.getMessage(), true);
		logError(errorLogEntity, simulatorInterface.getRequestId(), ex, errorCode);
		return interfaceApiResponse;
	}

	public TransactionApiResponse getLatestRejectedTransactions(String barcode) {
		try {
			log.info("<<start>>getLatestRejectedTransactions<<start>>");
			log.debug("Barcode is " + barcode);
			Transaction latestTransactionsFetchFromDb = null;
			RfidModuleStatus rfidModuleStatus = rfidModuleStatusRepository.getRfidStatusDetails();
			if (rfidModuleStatus.getRfidStatus() == true) {
				latestTransactionsFetchFromDb = transactionRespository.getRejectedTransactionWithRfidCheck(barcode);
			} else {
				latestTransactionsFetchFromDb = transactionRespository.getRejectedTransactionwithoutRfidCheck(barcode);
			}
			if (latestTransactionsFetchFromDb != null) {
				log.debug("Transactions fetched from DB: " + latestTransactionsFetchFromDb);
				final TransactionDto transactionToBeSend = transactionMapper
						.toTransactionDto(latestTransactionsFetchFromDb);
				return new TransactionApiResponse(transactionToBeSend, null, HttpStatus.OK,
						"Rejected Transaction Found", false);
			}
		} catch (final Exception e) {
			log.error("Exception in getLatestRejectedTransactions: ", e);
		}
		log.info("Rejected Transaction Not Found against" + barcode);
		return new TransactionApiResponse(null, null, HttpStatus.NOT_FOUND, "Rejected Transaction Not Found", true);
	}

	public TransactionForBarcodeScanPageApiResponse getLatestTransactionsForBarcodeScanPage(int count, int lineId) {
		log.info("<<start>>In method getLatestTransactionsForBarcodeScanPage<<start>>");
		final List<TransactionForBarcodeScanPage> transactionForBarcodeScanPages = new ArrayList<TransactionForBarcodeScanPage>();
		TransactionForBarcodeScanPage transaction = new TransactionForBarcodeScanPage();
		transaction.setModuleSerialNumber("AS2102081CTEST");
		transaction.setSunSimulatorName("SS1A");
		transaction.setTransactionTime("2021-01-01 00:00:00.000");
		transactionForBarcodeScanPages.add(transaction);
		log.info("<<start>>In method getLatestTransactionsForBarcodeScanPage<<start>>");
		return new TransactionForBarcodeScanPageApiResponse(transactionForBarcodeScanPages, HttpStatus.OK,
				"Transactions found", false);
	}

	private ModuleScanResponse validateAndSaveModuleTransaction(
			SunSimulatorModuleTransaction latestSunSimulatorModuleTransaction, int userId,
			ModuleScanRequest moduleScanRequest) {
		log.info("<<start>>validateAndSaveModuleTransaction<<start>>");
		log.info("In method validateAndSaveModuleTransaction" + latestSunSimulatorModuleTransaction + userId);
		final Transaction transactionMappedFromSunSimTransaction = transactionMapper
				.mapSunSimulatorModuleTransactionToTransaction(latestSunSimulatorModuleTransaction);
		log.info("Transaction Id Is " + transactionMappedFromSunSimTransaction.getId());
		log.info("SunsimPk is " + transactionMappedFromSunSimTransaction.getSunSimPk());
		transactionMappedFromSunSimTransaction.setUser(new User(userId));

		transactionMappedFromSunSimTransaction.setIsCompleted(false);
		transactionMappedFromSunSimTransaction.setIsTableUpdated(false);
		transactionMappedFromSunSimTransaction.setCreationTime(LocalDateTime.now());
		transactionMappedFromSunSimTransaction.setIsReviewed(false);
		transactionMappedFromSunSimTransaction.setIsApprovedByAdmin(false);
		transactionMappedFromSunSimTransaction.setPMax(String.valueOf(latestSunSimulatorModuleTransaction.getPMax()));
		RfidModuleStatus rfidModuleStatus = rfidModuleStatusRepository.getRfidStatusDetails();
		if (rfidModuleStatus.getRfidStatus() == true) {
			transactionMappedFromSunSimTransaction.setIsRfidSet(true);
		} else {
			transactionMappedFromSunSimTransaction.setIsRfidSet(false);
		}

		if (moduleScanRequest.getModeOfTransaction().equals(ModeOfTransaction.OFFLINE.getModeOfTransaction())) {
			transactionMappedFromSunSimTransaction
					.setModeOfTransaction(ModeOfTransaction.OFFLINE.getModeOfTransaction());
			if (latestSunSimulatorModuleTransaction.getSunSimulatorId() == 0) {
				transactionMappedFromSunSimTransaction.setSunSimulator(null);
				transactionMappedFromSunSimTransaction
						.setRejectionRemark("Module Serial Number is not present in SunSimulator");
			} else {
				transactionMappedFromSunSimTransaction
						.setSunSimulator(new SunSimulator(latestSunSimulatorModuleTransaction.getSunSimulatorId()));
				updateTransactionWithValidationRemarks(transactionMappedFromSunSimTransaction);
			}
			transactionMappedFromSunSimTransaction.setOfflineGradingTime(moduleScanRequest.getOfflineGradingTime());
		} else {
			transactionMappedFromSunSimTransaction
					.setModeOfTransaction(ModeOfTransaction.ONLINE.getModeOfTransaction());
			transactionMappedFromSunSimTransaction
					.setSunSimulator(new SunSimulator(latestSunSimulatorModuleTransaction.getSunSimulatorId()));
			updateTransactionWithValidationRemarks(transactionMappedFromSunSimTransaction);
		}

		transactionMappedFromSunSimTransaction
				.setClassLabel(addingSpaceInClassLabel(latestSunSimulatorModuleTransaction.getClassLabel()));
		transactionMappedFromSunSimTransaction
				.setClassDescription(addingSpaceInClassLabel(latestSunSimulatorModuleTransaction.getClassLabel()));
		String originalClassLabelForPowerBin = latestSunSimulatorModuleTransaction.getClassLabel();
		String trimmedClassLabelForPowerBin = getPowerBin(originalClassLabelForPowerBin);
		transactionMappedFromSunSimTransaction.setPowerBin(trimmedClassLabelForPowerBin);
		log.info("Inserting transaction to DB");
		log.debug("Transaction to be mapped  " + transactionMappedFromSunSimTransaction);

		final Transaction savedTransaction = transactionRespository.save(transactionMappedFromSunSimTransaction);
		log.debug("Transaction saved to DB: " + savedTransaction);
		final ModuleScanResponse moduleScanResponse = moduleScanResponseMapper
				.mapTransactionToModuleScanResponse(savedTransaction);
		String originalClassLabel = latestSunSimulatorModuleTransaction.getClassLabel();
		String trimmedClassLabel = getPowerBin(originalClassLabel);
		moduleScanResponse.setPowerBin(trimmedClassLabel);
		moduleScanResponse.setSunSimulatorName(latestSunSimulatorModuleTransaction.getSunSimulatorName());
		log.debug("Sending moduleScanResponse: " + moduleScanResponse);
		log.info("<<end>>validateAndSaveModuleTransaction<<end>>");
		return moduleScanResponse;
	}

	// Power Bin
	private String getPowerBin(String input) {
		if (input == null || input.isEmpty()) {
			return input;
		}
		return input.length() > 4 ? input.substring(0, 4) : input;
	}

	private ModuleScanResponse saveFailedRFIDTransaction(ModuleScanRequest moduleScanRequest, String rejectionRemark,
			SunSimulatorModuleTransaction latestOptionalSunSimulatorModuleTransaction) {
		try {
			log.info("<<start>>saveFailedRFIDTransaction<<start>>");
			final Transaction failedTransaction = new Transaction();
			failedTransaction.setBarcode(moduleScanRequest.getModuleSerialNumber());
			failedTransaction.setUser(new User(moduleScanRequest.getUserId()));
			failedTransaction.setIsTableUpdated(false);
			failedTransaction.setCreationTime(LocalDateTime.now());
			failedTransaction.setIsReviewed(false);
			failedTransaction.setIsApprovedByAdmin(false);
			failedTransaction.setRejectionRemark(rejectionRemark);
			failedTransaction.setRemark1("Error While Veryfiying RFID");
			failedTransaction.setModeOfTransaction(moduleScanRequest.getModeOfTransaction());
			failedTransaction.setIsRejected(true);
			failedTransaction.setIsRfidSet(true);
			if (latestOptionalSunSimulatorModuleTransaction.getSunSimulatorId() == 0) {
				failedTransaction.setSunSimulator(null);
				failedTransaction.setIsCompleted(false);
			} else {
				failedTransaction.setSunSimulator(
						new SunSimulator(latestOptionalSunSimulatorModuleTransaction.getSunSimulatorId()));
				failedTransaction.setIsCompleted(true);
			}
//			failedTransaction
//					.setSunSimulator(new SunSimulator(latestOptionalSunSimulatorModuleTransaction.getSunSimulatorId()));
			if (latestOptionalSunSimulatorModuleTransaction.getSunSimulatorId() == 0) {
				failedTransaction.setSunSimulator(null);

			} else {
				failedTransaction.setSunSimulator(
						new SunSimulator(latestOptionalSunSimulatorModuleTransaction.getSunSimulatorId()));
			}
			final Transaction savedTransaction = transactionRespository.save(failedTransaction);
			log.debug("Transaction added successfully: " + savedTransaction);
			final ModuleScanResponse moduleScanResponse = moduleScanResponseMapper
					.mapTransactionToModuleScanResponse(savedTransaction);
			moduleScanResponse.setSunSimulatorName(latestOptionalSunSimulatorModuleTransaction.getSunSimulatorName());
			return moduleScanResponse;
		} catch (final Exception e) {
			log.error("Exception in saveFailedRFIDTransaction: ", e);
			return null;
		}
	}

	@Transactional
	public ModuleScanApiResponse scanModuleSerialNumber(ModuleScanRequest moduleScanRequest) {
		log.info("In method scanModuleSerialNumber");
		try {
			log.info("scanModuleSerialNumber endpoint with request: " + moduleScanRequest);
			log.info("scanModuleSerialNumber" + moduleScanRequest.getModuleSerialNumber());
			SunSimulatorModuleTransaction latestSunSimulatorModuleTransaction = null;
			LocalDateTime startTime = LocalDateTime.now();
			log.info("scanModuleSerialNumber Endpoint Started at " + startTime);
			Transaction transaction = new Transaction();
			transaction.setOfflineGradingTime(moduleScanRequest.getOfflineGradingTime());
			RfidModuleStatus rfidModuleStatus = rfidModuleStatusRepository.getRfidStatusDetails();
			SAPStatus sapStatus = sapStatusRepository.getSapStatusDetails();
			final Optional<SunSimulatorModuleTransaction> latestOptionalSunSimulatorModuleTransaction = fetchLatestSunSimulatorTransactionForBarcode(
					moduleScanRequest);
			if (latestOptionalSunSimulatorModuleTransaction.isPresent()) {
				latestSunSimulatorModuleTransaction = latestOptionalSunSimulatorModuleTransaction.get();
				log.info("latestSunSimulatorModuleTransaction " + latestSunSimulatorModuleTransaction);
				// call third party api
				// create private method input will be barcode num
				if (sapStatus.getSapStatus() == true) {
					final SAPApiResponse checkHUCreatedOrNotByCallingSAPApi = checkHUCreatedOrNotByCallingSAPApi(
							latestOptionalSunSimulatorModuleTransaction.get().getBarcode());
					if (checkHUCreatedOrNotByCallingSAPApi != null) {
						if (checkHUCreatedOrNotByCallingSAPApi.getD().getMsg() != null
								&& checkHUCreatedOrNotByCallingSAPApi.getD().getMsg().length() != 0) {
							latestOptionalSunSimulatorModuleTransaction.get().getBarcode();
							final Transaction transactionMappedFromSunSimTransaction = transactionMapper
									.mapSunSimulatorModuleTransactionToTransaction(
											latestSunSimulatorModuleTransaction.getBarcode());
							transactionMappedFromSunSimTransaction.setUser(new User(moduleScanRequest.getUserId()));
							transactionMappedFromSunSimTransaction
									.setOfflineGradingTime(moduleScanRequest.getOfflineGradingTime());
							if (latestSunSimulatorModuleTransaction.getSunSimulatorId() == 0) {
								transactionMappedFromSunSimTransaction.setSunSimulator(null);
								transactionMappedFromSunSimTransaction
										.setRejectionRemark("Module Serial Number is not present in SunSimulator");
								transactionMappedFromSunSimTransaction.setIsCompleted(false);
							} else {
								transactionMappedFromSunSimTransaction.setSunSimulator(
										new SunSimulator(latestSunSimulatorModuleTransaction.getSunSimulatorId()));
								transactionMappedFromSunSimTransaction.setIsCompleted(true);
							}
							transactionMappedFromSunSimTransaction.setIsTableUpdated(false);
							transactionMappedFromSunSimTransaction.setCreationTime(LocalDateTime.now());
							transactionMappedFromSunSimTransaction.setRejectionRemark("HU is already assigned ");
							transactionMappedFromSunSimTransaction
									.setModeOfTransaction(moduleScanRequest.getModeOfTransaction());
							if (moduleScanRequest.getModeOfTransaction()
									.equals(ModeOfTransaction.OFFLINE.getModeOfTransaction())) {
								final Transaction savedTransaction = transactionRespository
										.save(transactionMappedFromSunSimTransaction);
								log.info("Transaction saved to DB: " + savedTransaction);
								final ModuleScanResponse moduleScanResponse = moduleScanResponseMapper
										.mapTransactionToModuleScanResponse(savedTransaction);
								moduleScanResponse.setModuleLineName(moduleScanRequest.getModuleLineName());
								return new ModuleScanApiResponse(moduleScanResponse, HttpStatus.ALREADY_REPORTED,
										"HU already created", true);
							}
							return new ModuleScanApiResponse(null, HttpStatus.ALREADY_REPORTED, "HU already created",
									true);
						}
					} else {
						final Transaction transactionMappedFromSunSimTransaction = transactionMapper
								.mapSunSimulatorModuleTransactionToTransaction(
										latestSunSimulatorModuleTransaction.getBarcode());
						transactionMappedFromSunSimTransaction.setUser(new User(moduleScanRequest.getUserId()));
						if (latestSunSimulatorModuleTransaction.getSunSimulatorId() == 0) {
							transactionMappedFromSunSimTransaction.setSunSimulator(null);
							transactionMappedFromSunSimTransaction
									.setRejectionRemark("Module Serial Number is not present in SunSimulator");
							transactionMappedFromSunSimTransaction.setIsCompleted(false);
						} else {
							transactionMappedFromSunSimTransaction.setSunSimulator(
									new SunSimulator(latestSunSimulatorModuleTransaction.getSunSimulatorId()));
							transactionMappedFromSunSimTransaction.setIsCompleted(true);
						}
						transactionMappedFromSunSimTransaction.setIsTableUpdated(false);
						transactionMappedFromSunSimTransaction.setCreationTime(LocalDateTime.now());
						transactionMappedFromSunSimTransaction
								.setRejectionRemark("SAP application is down or delayed response from SAP");
						transactionMappedFromSunSimTransaction
								.setModeOfTransaction(moduleScanRequest.getModeOfTransaction());
						if (moduleScanRequest.getModeOfTransaction()
								.equals(ModeOfTransaction.OFFLINE.getModeOfTransaction())) {
							final Transaction savedTransaction = transactionRespository
									.save(transactionMappedFromSunSimTransaction);
							log.info("Transaction saved to DB: " + savedTransaction);
							final ModuleScanResponse moduleScanResponse = moduleScanResponseMapper
									.mapTransactionToModuleScanResponse(savedTransaction);
							return new ModuleScanApiResponse(moduleScanResponse, HttpStatus.SERVICE_UNAVAILABLE,
									"SAP application is down or delayed response from SAP", true);
						}
						return new ModuleScanApiResponse(null, HttpStatus.SERVICE_UNAVAILABLE,
								"SAP application is down or delayed response from SAP", true);
					}
				}
//				end of my method
				if (rfidModuleStatus.getRfidStatus() == true) {
					if (latestSunSimulatorModuleTransaction.getPMax() != null) {
						String rejectionRemark = null;
						String convertedPmaxUptoTwoDecimal = convertSunSimulatorPmaxValueToTwoDecimal(
								latestSunSimulatorModuleTransaction.getPMax());
						/*
						 * CompletableFuture<String> validateFuture = CompletableFuture.supplyAsync(()
						 * -> { return solarRFIDValidator.validate(moduleScanRequest,
						 * convertedPmaxUptoTwoDecimal);
						 */
						rejectionRemark = solarRFIDValidator.validate(moduleScanRequest, convertedPmaxUptoTwoDecimal);
						// });
						// rejectionRemark = validateFuture.get();
						if (rejectionRemark != null) {
							log.info("Rejection remark is {} " , rejectionRemark);
							final ModuleScanResponse savedTransaction = saveFailedRFIDTransaction(moduleScanRequest,
									rejectionRemark, latestSunSimulatorModuleTransaction);
							final ModuleScanApiResponse moduleScanApiResponse = new ModuleScanApiResponse(
									savedTransaction, HttpStatus.NOT_FOUND, rejectionRemark, true);
							return moduleScanApiResponse;
//							}
						}
					} else {
						// String pmaxNotFound = "Module Serial Number not found in this line please
						// select another line ";
						// + latestSunSimulatorModuleTransaction.getSunSimulatorName();
						String pmaxNotFound = "PMax value not Found in RFID Please select another line";
//								+ latestSunSimulatorModuleTransaction.getSunSimulatorName();
						// + latestSunSimulatorModuleTransaction.getSunSimulatorName();
						ModuleScanResponse savedTransactionResponse = saveFailedRFIDTransaction(moduleScanRequest,
								pmaxNotFound, latestOptionalSunSimulatorModuleTransaction.get());

						return new ModuleScanApiResponse(savedTransactionResponse, HttpStatus.NOT_FOUND, pmaxNotFound,
								true);
					}
				}

				log.info("Sun simulator transaction found: " + latestSunSimulatorModuleTransaction.getId());
				final ModuleScanResponse moduleScanResponse = validateAndSaveModuleTransaction(
						latestSunSimulatorModuleTransaction, moduleScanRequest.getUserId(), moduleScanRequest);
				if (null != moduleScanResponse) {
					moduleScanResponse.setModuleLineName(moduleScanRequest.getModuleLineName());
					final ModuleScanApiResponse moduleScanApiResponse = new ModuleScanApiResponse(moduleScanResponse,
							HttpStatus.OK, "Module transaction found", false);
					log.debug("Sending response for module scan request: " + moduleScanApiResponse);
					LocalDateTime endTime = LocalDateTime.now();
					Duration duration = Duration.between(startTime, endTime);
					long diff = duration.getSeconds();
					log.info(diff + " s: <<end>>scanModuleSerialNumber<<end>>");
					return moduleScanApiResponse;
				}
			}
		} catch (final SunSimualtorOfflineException ssoe) {
			log.error("SunSimualtorOfflineException in scanModuleSerialNumber: ", ssoe);
			return new ModuleScanApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, ssoe.getMessage(), true);
		} catch (final Exception e) {
			log.error("Exception in scanModuleSerialNumber: ", e);
		}
		log.debug("Module transaction not found for request: " + moduleScanRequest);
		return new ModuleScanApiResponse(null, HttpStatus.NOT_FOUND, "Module transaction not found", true);
	}

//	Start method
	private SAPApiResponse checkHUCreatedOrNotByCallingSAPApi(String barcode) {
		SAPInterface sapInterface = new SAPInterface();
		SAPInterfaceErrorLogEntity errorLogEntity = new SAPInterfaceErrorLogEntity();
		try {
			log.info("GradingUiFacadeService :: checkHUCreatedOrNotByCallingSAPApi:: Start :: ");
			SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
			factory.setConnectTimeout(3000); // Set the connection timeout to 2 seconds
			factory.setReadTimeout(3000); // Set the read timeout to 2 seconds
			// RestTemplate restTemplate = new RestTemplate();
			String sapCallingURL;
			if (mockApi == false) {
				restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor(SAPUsername, SAPPassword));
				sapCallingURL = SAPUrl.concat("('" + barcode + "')" + "?$format=json");
			} else {
				// sapCallingURL = SAPUrl.concat("('" + barcode + "')" + "?$format=json");
				sapCallingURL = "https://solar.app.surajinformatics.in/sap-mock-api/sap/opu/odata/sap/ZPP_HU_ASSG_SUN_SIM_SRV/Get_HUDetailSet/"
						+ barcode;
			}
			log.info(sapCallingURL);
			log.info("Registering Interface Information");
			sapInterface.setRequestUrl(sapCallingURL);
			sapInterface = registerInterfaceInformationForSAP(sapInterface);
			log.info("Getting response from SAP");
			ResponseEntity<SAPApiResponse> apiResponse = restTemplate.exchange(sapCallingURL, HttpMethod.GET, null,
					SAPApiResponse.class);
			log.info(sapCallingURL);
			if (apiResponse != null && apiResponse.getBody().getD().get__metadata() != null) {
				log.info("GradingUiFacadeService :: checkHUCreatedOrNotByCallingSAPApi:: " + apiResponse.getBody());
				log.info("GradingUiFacadeService :: checkHUCreatedOrNotByCallingSAPApi:: End Resp :: ");
				sapInterface.setResponseObject(conversionUtil.getObjectAsJsonString(apiResponse));
				sapInterface.setResponseTimestamp(LocalDateTime.now());
				sapInterface.setStatus(RequestStatus.SUCCESSFUL);
				sapInterfaceRepository.save(sapInterface);
				return apiResponse.getBody();
			} else {
				log.info("GradingUiFacadeService :: checkHUCreatedOrNotByCallingSAPApi:: End Resp :: ");
				sapInterface.setResponseObject(conversionUtil.getObjectAsJsonString(apiResponse));
				sapInterface.setResponseTimestamp(LocalDateTime.now());
				sapInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);
				sapInterfaceRepository.save(sapInterface);
				return apiResponse.getBody();
			}
		} catch (ConstraintViolationException cve) {
			log.error("Validation error: {}", cve.getMessage());
			log.error("ConstraintViolationException occurred: {}", cve);
			handleExceptionForSap(sapInterface, errorLogEntity, cve, HttpStatus.EXPECTATION_FAILED,
					ErrorStatusCodes.VALIDATION_ERROR);
			sapInterface = registerInterfaceInformationForSAP(sapInterface);
		} catch (DataIntegrityViolationException dive) {
			log.error("Data integrity violation: {}", dive.getMessage());
			log.error("DataIntegrityViolationException occurred: {}", dive);
			handleExceptionForSap(sapInterface, errorLogEntity, dive, HttpStatus.INTERNAL_SERVER_ERROR,
					ErrorStatusCodes.UNIQUE_KEY_ERROR);
			sapInterface.setRequestId(null);
			sapInterface = registerInterfaceInformationForSAP(sapInterface);
		} catch (RestClientException ve) {
			log.error("SAP API Not Reachable: {}", ve.getMessage());
			log.error("RestClientException occurred: {}", ve);
			handleExceptionForSap(sapInterface, errorLogEntity, ve, HttpStatus.SERVICE_UNAVAILABLE,
					ErrorStatusCodes.SERVICE_NOT_AVIALABLE);
			sapInterface.setResponseObject(conversionUtil.getObjectAsJsonString(ve));
			sapInterface.setResponseTimestamp(LocalDateTime.now());
			sapInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);
			sapInterface = registerInterfaceInformationForSAP(sapInterface);
		}
		sapInterfaceRepository.save(sapInterface);
		return null;
	}

	private InterfaceApiResponse handleExceptionForSap(SAPInterface simulatorInterface,
			SAPInterfaceErrorLogEntity errorLogEntity, Exception ex, HttpStatus statusCode,
			ErrorStatusCodes errorCode) {
		log.info("Handling Exception");
		InterfaceApiResponse interfaceApiResponse = new InterfaceApiResponse(statusCode, ex.getMessage(), true);
		logErrorForSap(errorLogEntity, simulatorInterface.getRequestId(), ex, errorCode);
		List<SAPInterfaceErrorLogEntity> errorLogEntities = Collections.singletonList(errorLogEntity);
		simulatorInterface.setSAPInterfaceErrorLogEntityIds(errorLogEntities);
		return interfaceApiResponse;
	}

	private void logErrorForSap(SAPInterfaceErrorLogEntity errorLogEntity, String requestId, Exception ex,
			ErrorStatusCodes errorCode) {
		log.info("Logging Error");
		errorLogEntity.setMessage(ex.getMessage());
		errorLogEntity.setRequestId(requestId);
		errorLogEntity.setStackTrace(conversionUtil.convertStackTraceAsString(ex));
		errorLogEntity.setErrorStatusCode(errorCode);
		errorLogEntity.setClassName(this.getClass().getSimpleName());
		setAuditFieldsForSAP(errorLogEntity);
		interfaceErrorLogEntityRepository.save(errorLogEntity);
		SAPInterface sapInterface = new SAPInterface();
		List<SAPInterfaceErrorLogEntity> errorLogEntities = Collections.singletonList(errorLogEntity);
		sapInterface.setSAPInterfaceErrorLogEntityIds(errorLogEntities);

	}

	private void setAuditFieldsForSAP(SAPInterfaceErrorLogEntity errorLogEntity) {
		AuditEntity auditEntity = new AuditEntity();
		setAuditFields(auditEntity);
		errorLogEntity.setAuditEntity(auditEntity);
	}

	private SAPInterface registerInterfaceInformationForSAP(SAPInterface sapInterface) {
		log.info("Registering Interface Information");
		sapInterface.setRequestObject(conversionUtil.getObjectAsJsonString(sapInterface.getRequestUrl()));
		sapInterface.setStatus(RequestStatus.REQUEST_RECEIVED);
		sapInterface.setClassName(this.getClass().getSimpleName());
		sapInterface.setRequestId(generateRequestIdForSAP("SE"));
		setAuditFieldsForSAP(sapInterface);
		return sapInterfaceRepository.save(sapInterface);
	}

	private void setAuditFieldsForSAP(SAPInterface sapInterface) {
		AuditEntity auditEntity = new AuditEntity();
		setAuditFields(auditEntity);
		sapInterface.setAuditEntity(auditEntity);
	}

	private String generateRequestIdForSAP(String initials) {
		Random random = new Random();
		int number = random.nextInt(9000000) + 1000000;
		return initials + number;
	}

	// End Method
	@Transactional
	public GradingSubmitApiResponse submitGradingInput(GradingSubmitRequest gradingSubmitRequest) {
		log.info("<<start>>submitGradingInput<<start>>");
		try {
			log.info("submitGradingInput " + gradingSubmitRequest.getModuleSerialNumber());
			LocalDateTime startTime = LocalDateTime.now();
			log.info("submitGradingInput Enpoint Started at " + startTime);
			final Optional<Transaction> optionalTransactionById = transactionRespository
					.findByTransactionId(gradingSubmitRequest.getTransactionId());
			if (optionalTransactionById.isPresent()) {
				final Transaction transactionById = optionalTransactionById.get();
				log.debug("Transaction found: " + transactionById);
				transactionById.setGrade(new Grade(gradingSubmitRequest.getGradeId()));
				transactionById.setElectricalDefectCode(
						new ElectricalDefectCode(gradingSubmitRequest.getElectricalDefectId()));
				transactionById.setElDefectLocation(gradingSubmitRequest.getElectricalDefectLocation());
				transactionById.setIsTableUpdated(true);
				transactionById.setVisualDefectCode(new VisualDefectCode(gradingSubmitRequest.getVisualDefectId()));
				transactionById.setVisualDefectLocation(gradingSubmitRequest.getVisualDefectLocation());
				transactionById.setRemark1(gradingSubmitRequest.getRemark1());
				transactionById.setRemark2(gradingSubmitRequest.getRemark2());
				transactionById.setIsCompleted(true);
				transactionById.setIsReviewed(false);
				transactionRespository.save(transactionById);
				final GradingSubmitApiResponse gradingSubmitApiResponse = new GradingSubmitApiResponse(
						gradingSubmitRequest.getModuleSerialNumber(), HttpStatus.OK, "Transaction submitted", false);
				log.info("Transaction updated, sending response: " + gradingSubmitApiResponse.getModuleSerialNumber());
				LocalDateTime endTime = LocalDateTime.now();
				long diff = ChronoUnit.SECONDS.between(startTime, endTime);
				log.info(diff + " s :<<end>>submitGradingInput<<end>>");
				log.info("<<end>>submitGradingInput<<end>>");
				return gradingSubmitApiResponse;
			} else {
				GradingSubmitApiResponse responseToSend = new GradingSubmitApiResponse(
						gradingSubmitRequest.getModuleSerialNumber(), HttpStatus.NOT_FOUND,
						"Transaction Already Submitted", true);
				return responseToSend;
			}
		} catch (final Exception e) {
			log.error("Exception in submitGradingInput: ", e);
		}
		log.info("Transaction not found for: " + gradingSubmitRequest);
		return new GradingSubmitApiResponse(gradingSubmitRequest.getModuleSerialNumber(), HttpStatus.NOT_FOUND,
				"Transaction not found", true);
	}

	@Transactional
	public GradingSubmitApiResponse updateRejectedTransaction(GradingSubmitRequest gradingSubmitRequest) {
		log.info("<<start>>In method updateRejectedTransaction<<start>>");
		try {
			final Optional<Transaction> rejectedTransactionsFetchFromDb = transactionRespository
					.findByRejectedTransactionId(gradingSubmitRequest.getTransactionId());
			if (rejectedTransactionsFetchFromDb.isPresent()) {
				final Transaction rejectedTransactionFetchedFromDb = rejectedTransactionsFetchFromDb.get();
				log.debug("Rejected Transaction Fetched from Db" + rejectedTransactionFetchedFromDb);
				rejectedTransactionFetchedFromDb.setIsApprovedByAdmin(gradingSubmitRequest.getIsApprovedByAdmin());
				rejectedTransactionFetchedFromDb.setReviewRemark(gradingSubmitRequest.getRemark1());
				rejectedTransactionFetchedFromDb.setIsReviewed(true);
				rejectedTransactionFetchedFromDb.setIsCompleted(gradingSubmitRequest.getIsApprovedByAdmin());
				rejectedTransactionFetchedFromDb.setUser(new User(gradingSubmitRequest.getUserId()));
				if (rejectedTransactionFetchedFromDb.getIsApprovedByAdmin()) {
					rejectedTransactionFetchedFromDb.setGrade(new Grade(gradingSubmitRequest.getGradeId()));
					rejectedTransactionFetchedFromDb.setElectricalDefectCode(
							new ElectricalDefectCode(gradingSubmitRequest.getElectricalDefectId()));
					rejectedTransactionFetchedFromDb
							.setElDefectLocation(gradingSubmitRequest.getElectricalDefectLocation());
					rejectedTransactionFetchedFromDb
							.setVisualDefectCode(new VisualDefectCode(gradingSubmitRequest.getVisualDefectId()));
					rejectedTransactionFetchedFromDb
							.setVisualDefectLocation(gradingSubmitRequest.getVisualDefectLocation());
					rejectedTransactionFetchedFromDb.setRemark1(gradingSubmitRequest.getRemark2());
				} else
					rejectedTransactionFetchedFromDb.setGrade(gradeRespository.getFailedGradeName());

				final Transaction transactionSaveTodb = transactionRespository.save(rejectedTransactionFetchedFromDb);
				log.debug("Rejected Transaction updated to Db" + transactionSaveTodb);
				return new GradingSubmitApiResponse(null, HttpStatus.OK, "Rejected Transaction updated", false);
			} else {
				return new GradingSubmitApiResponse(null, HttpStatus.NOT_FOUND, "Rejected Transaction Already Updated",
						true);
			}
		} catch (final Exception e) {
			log.error("Exception in updateRejectedTransaction: ", e);
		}

		log.debug("Rejected transaction not found for request: " + gradingSubmitRequest);
		return new GradingSubmitApiResponse(null, HttpStatus.NOT_FOUND, "Rejected Transaction Not updated successfully",
				false);
	}

	private void updateTransactionWithValidationRemarks(Transaction transactionToBeValidated) {
		log.info("<<START>>updateTransactionWithValidationRemarks<<START>>");
		transactionToBeValidated.setIsRejected(false);
		final StringBuilder rejectionRemark = new StringBuilder();
		rejectionRemark.append(thresholdLegacyValidator.validate(transactionToBeValidated));
		transactionToBeValidated.setGlobalThresholdParameterMaster(
				globalThresholdParameterRepository.findAllActiveGlobalThresholdValue());
		rejectionRemark.append(systemThresholdWithToleranceValidator.validate(transactionToBeValidated));

		log.debug("PK of threshold table--> " + thresholdParamtersConfig.getId());
		ThresholdParameter thresholdParameter = new ThresholdParameter(thresholdParamtersConfig.getId());
		transactionToBeValidated.setThresholdParameter(thresholdParameter);

		if (isTechnologyWattageThresholdFlag == true) {
			// validateTransactionBasedOnNewThresholdValuesAndTolerance(transactionToBeValidated,
			// rejectionRemark);
			rejectionRemark.append(moduleSpecificValidator.validate(transactionToBeValidated));
		}

		if (rejectionRemark.length() > 0 && rejectionRemark.charAt(0) == ',') {
			rejectionRemark.delete(0, 2);
		}
		transactionToBeValidated.setRejectionRemark(rejectionRemark.toString());
		log.info("<<END>>updateTransactionWithValidationRemarks<<END>>");
	}

	private String addingSpaceInClassLabel(String classLabel) {
		log.info("<<start>>addingSpaceInClassLabel<<start>>");
		log.info(" ClassLabel is " + classLabel);
		try {
			if (classLabel == null) {
				log.info("ClassLabel is null, returning null");
				return null;
			}
			classLabel = classLabel.trim();
			if (classLabel != null && !classLabel.isEmpty() && classLabel.contains("W")) {
				int poistionOfW = classLabel.indexOf("W");
				classLabel = addCharInString(classLabel, ' ', poistionOfW + 1);
				return classLabel;
			}
		} catch (Exception e) {
			log.error(" Exception In addingSpaceInClassLabel ", e);
		}
		log.info("<<end>>addingSpaceInsClassLabel<<end>>");
		return null;
	}

	public String addCharInString(String str, char c, int pos) {
		StringBuffer stringBuffer = new StringBuffer(str);
		stringBuffer.insert(pos, c);
		return stringBuffer.toString();
	}

	public TransactionApiResponse getLatestTransactionBasedOnBarcodeNo(String moduleSerialNo) {
		log.info("<<start>>getLatestTransactionBasedOnBarcodeNo<<start>>");
		LocalDateTime startTime = LocalDateTime.now();
		log.info("Endpoint Started at " + startTime);
		try {
			final Optional<Transaction> transactionFetchedFromDb = transactionRespository
					.findPreviousTransactionBasedOnInputField(moduleSerialNo);
			if (transactionFetchedFromDb.isPresent()) {
				Transaction transactionToBeMapped = transactionFetchedFromDb.get();
				log.debug("Transaction to send " + transactionToBeMapped);
				TransactionDto transactionToBeSend = transactionMapper.toTransactionDto(transactionToBeMapped);
				transactionToBeSend.setLineName(transactionToBeMapped.getSunSimulator().getModuleLine().getName());
				String powerBin = transactionToBeSend.getClassLabel();
				powerBin = getPowerBin(powerBin);
				transactionToBeSend.setPowerBin(powerBin);
				LocalDateTime endTime = LocalDateTime.now();
				long diff = ChronoUnit.SECONDS.between(startTime, endTime);
				log.info(diff + " s :<<end>>getLatestTransactionBasedOnBarcodeNo<<end>>");
				return new TransactionApiResponse(transactionToBeSend, null, HttpStatus.OK,
						"Previous Transaction Found", false);
			} else {
				return new TransactionApiResponse(null, null, HttpStatus.NOT_FOUND, "Previous Transaction Not Found",
						true);
			}
		} catch (Exception e) {
			log.error(" Exception In getLatestTransactionBasedOnBarcodeNo ", e);
		}
		LocalDateTime endTime = LocalDateTime.now();
		long diff = ChronoUnit.SECONDS.between(startTime, endTime);
		log.info(diff + " s :<<end>>getLatestTransactionBasedOnBarcodeNo<<end>>");
		return new TransactionApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", true);
	}

	public TransactionPageApiResponse getAllPerviousTransactionBasedOnBarcodeNo(String barcodes, Optional<Integer> page,
			Optional<Integer> size) {
		log.info("<<start>>getAllPerviousTransactionBasedOnBarcodeNo<<start>>");
		LocalDateTime startTime = LocalDateTime.now();
		log.info("Endpoint Started at " + startTime);
		try {
			String[] barcodeToFetch = barcodes.split(",");
			log.info("barcodeToFetch " + barcodeToFetch[1]);
			List<Transaction> transactionToBeMapped = new ArrayList<Transaction>();
			for (String barcode : barcodeToFetch) {
				List<Transaction> transactionFetchedFromDb = transactionRespository
						.findAllPreviousTransactionBasedOnInputField(barcode);

				if (transactionFetchedFromDb != null && !transactionFetchedFromDb.isEmpty()) {
					transactionToBeMapped.addAll(transactionFetchedFromDb);
				}

			}
			String fullyQualifiedFilePath = createFolderFileStructureForCsv();

			TransactionDto dto = new TransactionDto();
			// dto.setFilepath(fullyQualifiedFilePath);
			asyncProcessor.retrieveTransactionsAndCreateCSVForTransactionBasedOnBarcodeNo(transactionToBeMapped,
					fullyQualifiedFilePath);

			Page<Transaction> transactionToMap = convertListToPage(transactionToBeMapped, page, size);

			Page<TransactionDto> transactionsToBeSendToUI = transactionMapper
					.mapTransactionToTransactionDto(transactionToMap);
			LocalDateTime endTime = LocalDateTime.now();
			long diff = ChronoUnit.SECONDS.between(startTime, endTime);
			log.info(diff + " s :<<end>>getAllPerviousTransactionBasedOnBarcodeNo<<end>>");
			return new TransactionPageApiResponse(transactionsToBeSendToUI, HttpStatus.FOUND,
					"Previous Transactions Found For this Module", false);

		} catch (Exception e) {
			log.error(" Exception In getAllPerviousTransactionBasedOnBarcodeNo ", e);
		}
		return new TransactionPageApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", true);
	}

	private Page<Transaction> convertListToPage(List<Transaction> transactionToBeMapped, Optional<Integer> page,
			Optional<Integer> size) {
		log.info("<<start>>convertListToPage<<start>>");
		Pageable paging = PageRequest.of(page.get(), size.get());
		int start = Math.min((int) paging.getOffset(), transactionToBeMapped.size());
		int end = Math.min((start + paging.getPageSize()), transactionToBeMapped.size());
		Page<Transaction> pageToSend = new PageImpl<>(transactionToBeMapped.subList(start, end), paging,
				transactionToBeMapped.size());
		log.info("<<endrt>>convertListToPage<<end>>");
		return pageToSend;
	}

//TODO
// Changes done to remove pmax validation coming from sunsimulator mentioned by client 
// done on 18-04-2024

	public String convertSunSimulatorPmaxValueToTwoDecimal(String pMax) {
		log.info("<<start>>convertSunSimulatorPmaxValueToTwoDecimal<<start>>");
		log.info("Value For Pmax From Sunsimulator is " + pMax);
		Double d = Double.valueOf(pMax);
		df.setRoundingMode(RoundingMode.DOWN);
		String twoDecimalPoint = df.format(d);
		log.info("Converted Sunsiumlator Pmax Value upto two decimal " + twoDecimalPoint);
		log.info("<<end>>convertSunSimulatorPmaxValueToTwoDecimal<<end>>");
		return twoDecimalPoint;
	}

	private String createFolderFileStructureForCsv() {
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HHss");
		LocalDateTime now = LocalDateTime.now();

		String folderName = baseFolder;
		String fullyQualifiedFilePath = folderName.concat(dtf.format(now));
		fullyQualifiedFilePath = fullyQualifiedFilePath.replaceAll(" ", "_").replaceAll("-", "_");
		log.info("File Path  " + fullyQualifiedFilePath);

		boolean isExist = new File(fullyQualifiedFilePath).exists();
		if (!isExist) {
			new File(fullyQualifiedFilePath).mkdir();
		}
		return fullyQualifiedFilePath;
	}
}