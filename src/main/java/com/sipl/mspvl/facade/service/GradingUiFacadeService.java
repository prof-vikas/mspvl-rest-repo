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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import javax.persistence.EntityNotFoundException;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sipl.mspvl.config.ThresholdParamtersConfig;
import com.sipl.mspvl.dao.entities.AuditEntity;
import com.sipl.mspvl.dao.entities.CommonInterface;
import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dao.entities.ErrorLogEntity;
import com.sipl.mspvl.dao.entities.Grade;
import com.sipl.mspvl.dao.entities.RequestType;
import com.sipl.mspvl.dao.entities.RfidModuleStatus;
import com.sipl.mspvl.dao.entities.SAPStatus;
import com.sipl.mspvl.dao.entities.Settings;
import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.entities.ThresholdParameter;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.entities.VisualDefectCode;
import com.sipl.mspvl.dao.repositories.CommonInterfaceRepository;
import com.sipl.mspvl.dao.repositories.ElectricalDefectCodeRespository;
import com.sipl.mspvl.dao.repositories.ErrorLogEntityRepository;
import com.sipl.mspvl.dao.repositories.GlobalThresholdParameterRepository;
import com.sipl.mspvl.dao.repositories.GradeRespository;
import com.sipl.mspvl.dao.repositories.RequestTypeRepository;
import com.sipl.mspvl.dao.repositories.RfidModuleStatusRepository;
import com.sipl.mspvl.dao.repositories.SapStatusRepository;
import com.sipl.mspvl.dao.repositories.SettingsRepository;
import com.sipl.mspvl.dao.repositories.SunSimulatorRespository;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.dao.repositories.VisualDefectCodeRespository;
import com.sipl.mspvl.dao.service.sp.StoredProcedureService;
import com.sipl.mspvl.dtos.TransactionDto;
import com.sipl.mspvl.dtos.TransactionForBarcodeScanPage;
import com.sipl.mspvl.enums.ErrorStatusCodes;
import com.sipl.mspvl.enums.ModeOfTransaction;
import com.sipl.mspvl.enums.RequestStatus;
import com.sipl.mspvl.enums.RequestTypeEnum;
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
import com.sipl.mspvl.response.TransactionApiResponse;
import com.sipl.mspvl.response.TransactionForBarcodeScanPageApiResponse;
import com.sipl.mspvl.response.TransactionPageApiResponse;
import com.sipl.mspvl.utilites.AsyncProcessor;
import com.sipl.mspvl.utilites.IncomingMessageParser;
import com.sipl.mspvl.validator.SAPValidator;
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
//	@Autowired
//	RestTemplate restTemplate;

	@Autowired
	@Qualifier("SolarRFIDValidator")
	private IPreSunSimValidator solarRFIDValidator;

	@Autowired
	private SAPValidator sapValidator;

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

//	@Autowired
//	private ConversionUtil conversionUtil;

	@Autowired
	private IncomingMessageParser incomingMessageParser;

	@Autowired
	private ErrorLogEntityRepository errorLogEntityRepository;

	@Autowired
	private CommonInterfaceRepository commonInterfaceRepository;

	@Autowired
	private RequestTypeRepository requestTypeRepository;
	
	@Autowired
	private ElectricalDefectCodeRespository electricalDefectCodeRespository;
	
//	 @Autowired
//	 private SapProcessingService sapProcessingService;
	
	@Autowired
	private VisualDefectCodeRespository visualDefectCodeRespository;
	private final RestTemplate restTemplate;
	private final SettingsRepository settingsRepository;
	private static final String SETTINGS_KEY = "PostSapApi";

	@Autowired
	public GradingUiFacadeService(@Qualifier("customRestTemplate") RestTemplate customRestTemplate,
			SettingsRepository settingsRepository) {
		this.restTemplate = customRestTemplate;
		this.settingsRepository = settingsRepository;
	}

	private Optional<SunSimulatorModuleTransaction> fetchLatestSunSimulatorTransactionForBarcode(
	        ModuleScanRequest moduleScanRequest) throws SunSimualtorOfflineException {
	    log.info("fetchLatestSunSimulatorTransactionforBarcode for module line: {}", 
	            moduleScanRequest.getModuleLineId());

	    List<SunSimulator> sunSimulatorsList = (List<SunSimulator>) this.sunSimulatorRespository
	            .getSunSimulatorsByModuleLineId(moduleScanRequest.getModuleLineId().intValue(),
	                    moduleScanRequest.getModuleLineName());

	    if (sunSimulatorsList.isEmpty()) {
	        throw new SunSimualtorOfflineException("No Sun Simulators configured for this module line");
	    }

	    List<SunSimulatorModuleTransaction> sunSimulatorModuleTransactionList = new ArrayList<>();
	    List<String> listOfOfflineSunSimulators = new ArrayList<>();
	    List<String> listOfNotFoundSunSimulators = new ArrayList<>();
	    
	    boolean foundInAnySimulator = false;
	    boolean atLeastOneSimulatorOnline = false;

	    for (SunSimulator sunSimulator : sunSimulatorsList) {
	        CommonInterface commonInterface = new CommonInterface();
	        ErrorLogEntity errorLogEntity = new ErrorLogEntity();
	        
	        try {
	            if (!sunSimulator.isSunSimulatorOnline()) {
	                listOfOfflineSunSimulators.add(sunSimulator.getName());
	                continue;
	            }
	            
	            atLeastOneSimulatorOnline = true;
	            
	            final String spRestUrl = spresponse + "/scan/" + moduleScanRequest.getModuleSerialNumber() + "/"
	                    + sunSimulator.getServerName();
	            
	            commonInterface.setRequestType(checkRequestTypeExist(RequestTypeEnum.SUN_SIMULATOR_API_CALL.getRequestTypeId()));
	            commonInterface.setRequestId(moduleScanRequest.getRequestId());
	            commonInterface.setBarcode(moduleScanRequest.getModuleSerialNumber());
	            commonInterface.setRequestUrl(spRestUrl);
	            commonInterface.setRequestObject(incomingMessageParser.parseObjectToJsonString(moduleScanRequest));
	            commonInterface = registerInterfaceInformation(commonInterface);
	            
	            SunSimulatorModuleTransaction sunSimulatorModuleTransaction = storedProcedureService
	                    .getModuleTranscationForServer(moduleScanRequest.getModuleSerialNumber(),
	                            sunSimulator.getServerName());
	            
	            if (sunSimulatorModuleTransaction != null && 
	                sunSimulatorModuleTransaction.getBarcode() != null &&
	                sunSimulatorModuleTransaction.getBarcode().equals(moduleScanRequest.getModuleSerialNumber())) {
	                
	                foundInAnySimulator = true;
	                sunSimulatorModuleTransaction.setSunSimulatorName(sunSimulator.getName());
	                sunSimulatorModuleTransaction.setSunSimulatorId(sunSimulator.getId().intValue());
	                sunSimulatorModuleTransactionList.add(sunSimulatorModuleTransaction);
	                
	                commonInterface.setResponseObject(
	                        incomingMessageParser.parseObjectToJsonString(sunSimulatorModuleTransaction));
	                commonInterface.setResponseTimestamp(LocalDateTime.now());
	                commonInterface.setStatus(RequestStatus.SUCCESSFUL);
	                commonInterfaceRepository.save(commonInterface);
	                
	            } else {
	                listOfNotFoundSunSimulators.add(sunSimulator.getName());
	                commonInterface.setResponseObject("Module not found in this Sun Simulator");
	                commonInterface.setResponseTimestamp(LocalDateTime.now());
	                commonInterface.setStatus(RequestStatus.NOT_FOUND);
	                commonInterfaceRepository.save(commonInterface);
	            }
	            
	        } catch (SunSimualtorOfflineException ssoe) {
	            listOfOfflineSunSimulators.add(sunSimulator.getName());
	            handleException(commonInterface, errorLogEntity, ssoe, HttpStatus.EXPECTATION_FAILED,
	                    ErrorStatusCodes.NOT_FOUND);
	            commonInterface.setResponseTimestamp(LocalDateTime.now());
	            commonInterface.setStatus(RequestStatus.SEND_FAILED);
	            commonInterfaceRepository.save(commonInterface);
	            
	        } catch (RestClientException ve) {
	            listOfOfflineSunSimulators.add(sunSimulator.getName());
	            handleException(commonInterface, errorLogEntity, ve, HttpStatus.SERVICE_UNAVAILABLE,
	                    ErrorStatusCodes.SERVICE_NOT_AVIALABLE);
	            commonInterface.setResponseTimestamp(LocalDateTime.now());
	            commonInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);
	            commonInterfaceRepository.save(commonInterface);
	            
	        } catch (Exception e) {
	            handleException(commonInterface, errorLogEntity, e, HttpStatus.INTERNAL_SERVER_ERROR,
	                    ErrorStatusCodes.UNKNOWN_ERROR);
	            commonInterface.setResponseTimestamp(LocalDateTime.now());
	            commonInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);
	            commonInterfaceRepository.save(commonInterface);
	        }
	    }

	    if (!atLeastOneSimulatorOnline) {
	        String errorMessage;
	        if (listOfOfflineSunSimulators.size() > 1) {
	            errorMessage = String.format("All Sun Simulators (%s) are offline", 
	                String.join(", ", listOfOfflineSunSimulators));
	        } else {
	            errorMessage = String.format("Sun Simulator %s is offline", 
	                listOfOfflineSunSimulators.get(0));
	        }
	        log.error(errorMessage);
	        throw new SunSimualtorOfflineException(errorMessage);
	    }

	    if (!foundInAnySimulator) {
	        String errorMessage;
	        if (listOfNotFoundSunSimulators.size() > 1) {
	            errorMessage = String.format("Module %s not found in any Sun Simulator. Checked in: %s", 
	                moduleScanRequest.getModuleSerialNumber(), 
	                String.join(", ", listOfNotFoundSunSimulators));
	        } else if (listOfNotFoundSunSimulators.size() == 1) {
	            errorMessage = String.format("Module %s not found in Sun Simulator: %s", 
	                moduleScanRequest.getModuleSerialNumber(), 
	                listOfNotFoundSunSimulators.get(0));
	        } else {
	            errorMessage = String.format("Module %s not found in any Sun Simulator", 
	                moduleScanRequest.getModuleSerialNumber());
	        }
	        
	        SunSimulatorModuleTransaction offlineTransaction = new SunSimulatorModuleTransaction();
	        offlineTransaction.setBarcode(moduleScanRequest.getModuleSerialNumber());
	        offlineTransaction.setRemark(errorMessage);
	        sunSimulatorModuleTransactionList.add(offlineTransaction);
	        
	        return Optional.of(offlineTransaction);
	    }

	    return sunSimulatorModuleTransactionList
	            .stream().max(Comparator.comparing(SunSimulatorModuleTransaction::getCreationTime,
	                    Comparator.nullsLast(Comparator.naturalOrder())));
	}
//	private Optional<SunSimulatorModuleTransaction> fetchLatestSunSimulatorTransactionForBarcode(
//			ModuleScanRequest moduleScanRequest) throws SunSimualtorOfflineException {
//		log.info("<<start>>fetchLatestSunSimulatorTransactionforBarcode<<start>>");
//		log.debug("fetchLatestSunSimulatorTransactionforBarcode for scan request: : " + moduleScanRequest);
//
//		// Additional logs
//		log.info("Fetching Sun Simulators for module line: {}, module line name: {}",
//				moduleScanRequest.getModuleLineId(), moduleScanRequest.getModuleLineName());
//
//		List<SunSimulator> sunSimulatorsList = (List<SunSimulator>) this.sunSimulatorRespository
//				.getSunSimulatorsByModuleLineId(moduleScanRequest.getModuleLineId().intValue(),
//						moduleScanRequest.getModuleLineName());
//		log.info("Sun Simulator list for module line: {}, response: {}", moduleScanRequest.getModuleLineId(),
//				sunSimulatorsList);
//
//		List<SunSimulatorModuleTransaction> sunSimulatorModuleTransactionList = new ArrayList<>();
//		List<String> listOfOfflineSunSimulators = new ArrayList<>();
//		CommonInterface commonInterface = new CommonInterface();
//		ErrorLogEntity errorLogEntity = new ErrorLogEntity();
//		log.info("Registering Interface Information");
//		log.info("Validating Request Dto");
//		// validationUtils.validateDto(moduleScanRequest);
//		log.info("Getting Sun Simulator Details from SP");
//		commonInterface
//				.setRequestType(checkRequestTypeExist(RequestTypeEnum.SUN_SIMULATOR_API_CALL.getRequestTypeId()));
//		commonInterface.setRequestId(moduleScanRequest.getRequestId());
//		commonInterface.setBarcode(moduleScanRequest.getModuleSerialNumber());
//
//		for (SunSimulator sunSimulator : sunSimulatorsList) {
//			try {
//				if (sunSimulator.isSunSimulatorOnline()) {
//					log.info("Calling stored procedure with ModuleSerialNumber: {}, SunSimulatorServerName: {}",
//							moduleScanRequest.getModuleSerialNumber(), sunSimulator.getServerName());
//					final String spRestUrl = spresponse + "/scan/" + moduleScanRequest.getModuleSerialNumber() + "/"
//							+ sunSimulator.getServerName();
//					SunSimulatorModuleTransaction sunSimulatorModuleTransaction = storedProcedureService
//							.getModuleTranscationForServer(moduleScanRequest.getModuleSerialNumber(),
//									sunSimulator.getServerName());
//					commonInterface.setRequestUrl(spRestUrl);
//					commonInterface.setRequestId(generateRequestId("SUN"));
//					commonInterface.setRequestObject(incomingMessageParser.parseObjectToJsonString(moduleScanRequest));
//					commonInterface = registerInterfaceInformation(commonInterface);
//					log.info("Response from SP: {}", sunSimulatorModuleTransaction);
//					if (null != sunSimulatorModuleTransaction) {
//						sunSimulatorModuleTransaction.setSunSimulatorName(sunSimulator.getName());
//						sunSimulatorModuleTransaction.setSunSimulatorId(sunSimulator.getId().intValue());
//						sunSimulatorModuleTransactionList.add(sunSimulatorModuleTransaction);
//						log.info("Sun Simulator Module Transaction added to the list: {}",
//								sunSimulatorModuleTransaction);
//						commonInterface.setResponseObject(
//								incomingMessageParser.parseObjectToJsonString(sunSimulatorModuleTransaction));
//						commonInterface.setResponseTimestamp(LocalDateTime.now());
//						commonInterface.setStatus(RequestStatus.SUCCESSFUL);
//					} else {
//						commonInterface.setResponseObject(
//								incomingMessageParser.parseObjectToJsonString(sunSimulatorModuleTransaction));
//						commonInterface.setResponseTimestamp(LocalDateTime.now());
//						commonInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);
//					}
//					commonInterfaceRepository.save(commonInterface);
//				} else {
//					listOfOfflineSunSimulators.add(sunSimulator.getName());
//					log.debug("Sun Simulator: {} is offline", sunSimulator.getName());
//				}
//				// continue;
//			} catch (ConstraintViolationException cve) {
//				log.error("Validation error: {}", cve.getMessage());
//				log.error("ConstraintViolationException occurred: {}", cve);
//				handleException(commonInterface, errorLogEntity, cve, HttpStatus.EXPECTATION_FAILED,
//						ErrorStatusCodes.VALIDATION_ERROR);
//				commonInterface.setResponseTimestamp(LocalDateTime.now());
//				commonInterface.setStatus(RequestStatus.SEND_FAILED);
//				commonInterfaceRepository.save(commonInterface);
//				return Optional.empty();
//			} catch (SunSimualtorOfflineException ssoe) {
//				log.error("SunSimualtorOfflineException: {} ", ssoe.getMessage());
//				log.error("SunSimualtorOfflineException {} ", ssoe);
//				listOfOfflineSunSimulators.add(sunSimulator.getName());
//				handleException(commonInterface, errorLogEntity, ssoe, HttpStatus.EXPECTATION_FAILED,
//						ErrorStatusCodes.NOT_FOUND);
//				commonInterface.setResponseTimestamp(LocalDateTime.now());
//				commonInterface.setStatus(RequestStatus.SEND_FAILED);
//				commonInterfaceRepository.save(commonInterface);
//				log.error("Sun Simulator is offline: " + sunSimulator.getName());
//			} catch (DataIntegrityViolationException dive) {
//				log.error("Data integrity violation: {}", dive.getMessage());
//				log.error("DataIntegrityViolationException occurred: {}", dive);
//				handleException(commonInterface, errorLogEntity, dive, HttpStatus.INTERNAL_SERVER_ERROR,
//						ErrorStatusCodes.UNIQUE_KEY_ERROR);
//				commonInterface.setRequestId(null);
//				commonInterface.setResponseTimestamp(LocalDateTime.now());
//				commonInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);
//				commonInterfaceRepository.save(commonInterface);
//				return Optional.empty();
//			} catch (RestClientException ve) {
//				log.error("SP API Not Reachable: {}", ve.getMessage());
//				log.error("RestClientException occurred: {}", ve);
//				handleException(commonInterface, errorLogEntity, ve, HttpStatus.SERVICE_UNAVAILABLE,
//						ErrorStatusCodes.SERVICE_NOT_AVIALABLE);
//				commonInterface.setResponseTimestamp(LocalDateTime.now());
//				commonInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);
//				commonInterfaceRepository.save(commonInterface);
//				return Optional.empty();
//			} catch (Exception cve) {
//				log.error("Exception occured: {}", cve.getMessage());
//				log.error("Exception: {}", cve);
//				handleException(commonInterface, errorLogEntity, cve, HttpStatus.EXPECTATION_FAILED,
//						ErrorStatusCodes.UNKNOWN_ERROR);
//				commonInterface.setResponseTimestamp(LocalDateTime.now());
//				commonInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);
//				commonInterfaceRepository.save(commonInterface);
//				return Optional.empty();
//			}
//		}
//
//		if (listOfOfflineSunSimulators.size() > 1)
//			throw new SunSimualtorOfflineException("Sun Simulators " + (String) listOfOfflineSunSimulators.get(0)
//					+ " and " + (String) listOfOfflineSunSimulators.get(1) + " are both offline");
//		if (listOfOfflineSunSimulators.size() == 1)
//			throw new SunSimualtorOfflineException(
//					"Sun Simulator " + (String) listOfOfflineSunSimulators.get(0) + " is offline");
//
//		if (sunSimulatorModuleTransactionList.isEmpty()) {
//			log.info("No transactions found for this module serial number. Saving only the ModuleSerialNumber.");
//			SunSimulatorModuleTransaction offlineTransaction = new SunSimulatorModuleTransaction();
//			offlineTransaction.setBarcode(moduleScanRequest.getModuleSerialNumber());
//			offlineTransaction.setRemark("No transactions found in any Sun Simulator");
//			sunSimulatorModuleTransactionList.add(offlineTransaction);
//		}
//
//		Optional<SunSimulatorModuleTransaction> latestSunSimualtorTransaction = sunSimulatorModuleTransactionList
//				.stream().max(Comparator.comparing(SunSimulatorModuleTransaction::getCreationTime,
//						Comparator.nullsLast(Comparator.naturalOrder())));
//
//		log.debug("Latest sun simulator transaction (optional): " + latestSunSimualtorTransaction);
//		return latestSunSimualtorTransaction;
//
//	}

	private CommonInterface registerInterfaceInformation(CommonInterface commonInterface) {
		log.info("Registering Interface Information");
		commonInterface.setStatus(RequestStatus.REQUEST_RECEIVED);
		commonInterface.setClassName(this.getClass().getSimpleName());
		setAuditFields(commonInterface);
		return commonInterfaceRepository.save(commonInterface);
	}

	private void setAuditFields(CommonInterface sunSimulatorInterface) {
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

	public void logError(ErrorLogEntity errorLogEntity, String requestId, Exception e, ErrorStatusCodes errorCode) {
		log.info("Logging Error");
		errorLogEntity.setMessage(e.getMessage());
		errorLogEntity.setRequestId(requestId);
		errorLogEntity.setStackTrace(incomingMessageParser.convertStackTraceAsString(e));
		errorLogEntity.setErrorStatusCode(errorCode);
		errorLogEntity.setClassName(this.getClass().getSimpleName());
		setAuditFields(errorLogEntity);
		errorLogEntityRepository.save(errorLogEntity);
	}

	private void setAuditFields(ErrorLogEntity errorLogEntity) {
		AuditEntity auditEntity = new AuditEntity();
		setAuditFields(auditEntity);
		errorLogEntity.setAuditEntity(auditEntity);
	}

	private InterfaceApiResponse handleException(CommonInterface simulatorInterface, ErrorLogEntity errorLogEntity,
			Exception ex, HttpStatus statusCode, ErrorStatusCodes errorCode) {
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

	private Optional<ModuleScanResponse> saveFailedRFIDTransaction(ModuleScanRequest moduleScanRequest,
			String rejectionRemark, SunSimulatorModuleTransaction latestOptionalSunSimulatorModuleTransaction) {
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
			final Transaction savedTransaction = transactionRespository.save(failedTransaction);
			log.debug("Transaction added successfully: " + savedTransaction);
			final ModuleScanResponse moduleScanResponse = moduleScanResponseMapper
					.mapTransactionToModuleScanResponse(savedTransaction);
			moduleScanResponse.setSunSimulatorName(latestOptionalSunSimulatorModuleTransaction.getSunSimulatorName());
			return Optional.of(moduleScanResponse);
		} catch (final Exception e) {
			log.error("Exception in saveFailedRFIDTransaction: ", e);
			return Optional.empty();
		}
	}

	@Transactional
	public ModuleScanApiResponse scanModuleSerialNumber(ModuleScanRequest moduleScanRequest) {
		log.info("In method scanModuleSerialNumber");
		try {
			LocalDateTime startTime = LocalDateTime.now();
			Transaction transaction = new Transaction();
			log.info("scanModuleSerialNumber Endpoint Started at " + startTime);
			log.info("scanModuleSerialNumber endpoint with request: " + moduleScanRequest);
			SunSimulatorModuleTransaction latestSunSimulatorModuleTransaction = null;
			transaction.setOfflineGradingTime(moduleScanRequest.getOfflineGradingTime());
			RfidModuleStatus rfidModuleStatus = rfidModuleStatusRepository.getRfidStatusDetails();
			SAPStatus sapStatus = sapStatusRepository.getSapStatusDetails();
			final Optional<SunSimulatorModuleTransaction> latestOptionalSunSimulatorModuleTransaction = fetchLatestSunSimulatorTransactionForBarcode(
					moduleScanRequest);
			if (!latestOptionalSunSimulatorModuleTransaction.isPresent()) {
				return new ModuleScanApiResponse(null, HttpStatus.NOT_FOUND, "Module transaction not found", true);
			}
			latestSunSimulatorModuleTransaction = latestOptionalSunSimulatorModuleTransaction.get();
			log.info("latestSunSimulatorModuleTransaction " + latestSunSimulatorModuleTransaction);
			if (sapStatus.getSapStatus() == true) {
				Optional<ModuleScanApiResponse> sapValidationResponse = sapValidator
						.validateSAPDetails(latestOptionalSunSimulatorModuleTransaction.get(), moduleScanRequest);
				if (sapValidationResponse.isPresent()) {
					return sapValidationResponse.get();
				}
			}
			if (rfidModuleStatus.getRfidStatus() == true) {
				if (latestSunSimulatorModuleTransaction.getPMax() == null) {
					String pmaxNotFound = "PMax value not Found in RFID Please select another line";
					Optional<ModuleScanResponse> savedTransactionResponse = saveFailedRFIDTransaction(moduleScanRequest,
							pmaxNotFound, latestOptionalSunSimulatorModuleTransaction.get());
					return new ModuleScanApiResponse(savedTransactionResponse.orElse(null), HttpStatus.NOT_FOUND,
							pmaxNotFound, true);
				}
				String convertedPmaxUptoTwoDecimal = convertSunSimulatorPmaxValueToTwoDecimal(
						latestSunSimulatorModuleTransaction.getPMax());
				String rejectionRemark = solarRFIDValidator.validate(moduleScanRequest, convertedPmaxUptoTwoDecimal);
				if (rejectionRemark != null) {
					log.info("Rejection remark is {} ", rejectionRemark);
					final Optional<ModuleScanResponse> savedTransaction = saveFailedRFIDTransaction(moduleScanRequest,
							rejectionRemark, latestSunSimulatorModuleTransaction);
					final ModuleScanApiResponse moduleScanApiResponse = new ModuleScanApiResponse(
							savedTransaction.orElse(null), HttpStatus.NOT_FOUND, rejectionRemark, true);
					return moduleScanApiResponse;
				}
			}
			log.info("Sun simulator transaction found: " + latestSunSimulatorModuleTransaction.getId());
			final ModuleScanResponse moduleScanResponse = validateAndSaveModuleTransaction(
					latestSunSimulatorModuleTransaction, moduleScanRequest.getUserId(), moduleScanRequest);
			if (moduleScanResponse != null) {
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
		} catch (final SunSimualtorOfflineException ssoe) {
			log.error("SunSimualtorOfflineException in scanModuleSerialNumber: ", ssoe);
			return new ModuleScanApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, ssoe.getMessage(), true);
		} catch (final Exception e) {
			log.error("Exception in scanModuleSerialNumber: ", e);
		}
		log.debug("Module transaction not found for request: " + moduleScanRequest);
		return new ModuleScanApiResponse(null, HttpStatus.NOT_FOUND, "Module transaction not found", true);
	}

	// End Method
	@Transactional
	public GradingSubmitApiResponse submitGradingInput(GradingSubmitRequest gradingSubmitRequest) {
		log.info("Processing grading submission for module serial number: {}",
				gradingSubmitRequest.getModuleSerialNumber());
		LocalDateTime startTime = LocalDateTime.now();
		String settingsKey = SETTINGS_KEY;
		CommonInterface commonInterface = new CommonInterface();
		commonInterface.setRequestId(generateRequestId("PostSAP"));
		commonInterface
				.setRequestType(checkRequestTypeExist(RequestTypeEnum.SAP_FINAL_GRADING_API_CALL.getRequestTypeId()));
		commonInterface.setRequestTimestamp(LocalDateTime.now());
		commonInterface.setStatus(RequestStatus.REQUEST_RECEIVED);
		commonInterface.setClassName(this.getClass().getSimpleName());
		try {
			final Optional<Transaction> optionalTransactionById = transactionRespository
					.findByTransactionId(gradingSubmitRequest.getTransactionId());
			if (optionalTransactionById.isPresent()) {
				updateTransactionWithGradingDetails(optionalTransactionById.get(), gradingSubmitRequest);
				transactionRespository.save(optionalTransactionById.get());
				String jsonPayload = prepareTransactionPayloadForSap(optionalTransactionById.get());
				commonInterface.setRequestObject(jsonPayload);
				commonInterface.setBarcode(gradingSubmitRequest.getModuleSerialNumber());
				Settings settings = settingsRepository.findBySettingKeyForSubmitGradingInput(settingsKey)
						.orElseThrow(() -> new EntityNotFoundException("settings key not found"));
				if (!settings.isEnabled()) {
					log.info("Skipping CommonInterface save as settings are disabled.");
					return new GradingSubmitApiResponse(gradingSubmitRequest.getModuleSerialNumber(), HttpStatus.OK,
							"Transaction submitted successfully", false);
				}
				//call to SAP API Via Aysnc
//				sapProcessingService.callSapApi(jsonPayload, settings,commonInterface);
				ResponseEntity<String> sapResponse = callSapApi(jsonPayload, settings);
				commonInterface.setRequestUrl(settings.getUrl());
				if (sapResponse.getStatusCode().is2xxSuccessful()) {
					commonInterface.setIsPosted(true);
				} else {
					log.warn("SAP API call failed. Setting status as PENDING.");
					commonInterface.setResponseObject("Failed to call SAP API: " + sapResponse.getBody());
					commonInterface.setIsPosted(false);
				}
				processSapApiResponse(sapResponse, commonInterface);
				commonInterfaceRepository.save(commonInterface);
				log.info("Transaction processed successfully for module serial number: {}",
						gradingSubmitRequest.getModuleSerialNumber());
				return new GradingSubmitApiResponse(gradingSubmitRequest.getModuleSerialNumber(), HttpStatus.OK,
						"Transaction submitted successfully", false);
			} else {
				GradingSubmitApiResponse responseToSend = new GradingSubmitApiResponse(
						gradingSubmitRequest.getModuleSerialNumber(), HttpStatus.NOT_FOUND,
						"Transaction Already Submitted", true);
				return responseToSend;
			}
		} catch (Exception e) {
			log.error("Error occurred during grading submission: {}", e.getMessage());
			commonInterface.setResponseObject("Error: " + e.getMessage());
			commonInterface.setResponseTimestamp(LocalDateTime.now());
			commonInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);
			commonInterfaceRepository.save(commonInterface);
			return new GradingSubmitApiResponse(gradingSubmitRequest.getModuleSerialNumber(),
					HttpStatus.INTERNAL_SERVER_ERROR, "Submission failed: " + e.getMessage(), true);
		} finally {
			long elapsedTime = ChronoUnit.SECONDS.between(startTime, LocalDateTime.now());
			log.info("Grading submission processing completed in {} seconds.", elapsedTime);
		}

	}

	private RequestType checkRequestTypeExist(int requestTypeId) {
		return requestTypeRepository.findByRequestTypeId(requestTypeId)
				.orElseThrow(() -> new EntityNotFoundException("RequestType with ID " + requestTypeId + " not found"));

	}

	private void updateTransactionWithGradingDetails(Transaction transaction,
			GradingSubmitRequest gradingSubmitRequest) {
		log.debug("Updating transaction details with grading input.");
		transaction.setGrade(new Grade(gradingSubmitRequest.getGradeId()));
		transaction.setElectricalDefectCode(new ElectricalDefectCode(gradingSubmitRequest.getElectricalDefectId()));
		transaction.setElDefectLocation(gradingSubmitRequest.getElectricalDefectLocation());
		transaction.setIsTableUpdated(true);
		transaction.setVisualDefectCode(new VisualDefectCode(gradingSubmitRequest.getVisualDefectId()));
		transaction.setVisualDefectLocation(gradingSubmitRequest.getVisualDefectLocation());
		transaction.setRemark1(gradingSubmitRequest.getRemark1());
		transaction.setRemark2(gradingSubmitRequest.getRemark2());
		transaction.setIsCompleted(true);
		transaction.setIsReviewed(false);
	}

	public ResponseEntity<String> callSapApi(String jsonPayload, Settings settings) {
		log.info("Preparing to call SAP API with settingsKey: {}", settings);

		if (settings == null) {
			log.error("Settings not found for key: {}", settings);
			throw new IllegalArgumentException("Settings not found for key: " + settings);
		}
		String url = settings.getUrl();
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		HttpEntity<String> requestEntity = new HttpEntity<>(jsonPayload, headers);

		log.info("Calling SAP API at URL: {}", url);
		try {
			return restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
		} catch (RestClientException ex) {
			log.error("SAP API call failed for URL: {}. Error: {}", url, ex.getMessage());
			return new ResponseEntity<>("SAP API call failed", HttpStatus.SERVICE_UNAVAILABLE);
		}
	}

	private void processSapApiResponse(ResponseEntity<String> sapResponse, CommonInterface commonInterface) {
		log.info("Processing SAP API response with status code: {}", sapResponse.getStatusCode());
		commonInterface.setResponseObject(sapResponse.getBody());
		log.info("ResponseObject for final grade {}", sapResponse.getBody());
		commonInterface.setResponseTimestamp(LocalDateTime.now());
		if (sapResponse.getStatusCode().is2xxSuccessful()) {
			log.info("SAP API response indicates success.");
			commonInterface.setStatus(RequestStatus.SUCCESSFUL);
		} else if (sapResponse.getStatusCode().is4xxClientError()) {
			log.warn("Client error returned by SAP API: {}", sapResponse.getStatusCode());
			commonInterface.setStatus(RequestStatus.REST_CLIENT_EXCEPTION);
		} else if (sapResponse.getStatusCode().is5xxServerError()) {
			log.error("Server error returned by SAP API: {}", sapResponse.getStatusCode());
			commonInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);
		} else {
			log.error("Unexpected status code from SAP API: {}", sapResponse.getStatusCode());
			commonInterface.setStatus(RequestStatus.SEND_FAILED);
		}
		commonInterfaceRepository.save(commonInterface);
	}

	private String prepareTransactionPayloadForSap(Transaction transaction) {
		log.debug("Preparing JSON payload for transaction ID: {}", transaction.getId());
		Map<String, Object> rowData = new LinkedHashMap<>();
		rowData.put("id", transaction.getId());
		rowData.put("trans_id", transaction.getId());
		rowData.put("module_no", transaction.getBarcode());
		Integer grade = transaction.getGrade().getId();
		Grade gradeName = gradeRespository.findByIdForSap(grade);
		rowData.put("grade", transaction.getGrade() != null ? gradeName.getName(): "NA");
		Integer visualDefectCode = transaction.getVisualDefectCode().getId();
		VisualDefectCode visualDefectCodeName = visualDefectCodeRespository.findByVisualDefectCodeId(visualDefectCode);
		rowData.put("vis_code", transaction.getVisualDefectCode() != null ? visualDefectCodeName.getDescription() : "NA");
		rowData.put("visual_defect_location",
				transaction.getVisualDefectLocation() != null ? transaction.getVisualDefectLocation() : "NA");
		rowData.put("el_defect_location",
				transaction.getElDefectLocation() != null ? transaction.getElDefectLocation() : "NA");
		rowData.put("remark1", transaction.getRemark1() != null ? transaction.getRemark1() : "NA");
		Integer electricalDefectCode = transaction.getElectricalDefectCode().getId();
		ElectricalDefectCode electricalDefectCodeName=electricalDefectCodeRespository.findByElectrcalDefectCodeId(electricalDefectCode);
		rowData.put("remark2",  transaction.getElectricalDefectCode() != null ?  electricalDefectCodeName.getDescription() : "NA");
		rowData.put("work_shift", "1");
		rowData.put("pmax", transaction.getPMax());
		rowData.put("voc", transaction.getVoc());
		rowData.put("isc", transaction.getIsc());
		rowData.put("vpmax", transaction.getVoltPMax());
		rowData.put("ipmax", transaction.getCurrentPMax());
		rowData.put("ff", transaction.getFf());
		rowData.put("rserie", transaction.getRserie());
		rowData.put("rshunt", transaction.getRshunt());
		rowData.put("irradiance", transaction.getIrradiance());
		rowData.put("module_efficiency", transaction.getModuleEfficiency());
		rowData.put("cell_efficiency", new HashMap<>());
		rowData.put("mod_temp", transaction.getModTemp());
		rowData.put("ambient_temp", transaction.getAmbientTemp());
		rowData.put("cell_area", transaction.getCellArea());
		rowData.put("class_label", transaction.getClassLabel());
		if (transaction.getIsRfidSet() == true) {
			rowData.put("rfid_status", "YES");
		} else {
			rowData.put("rfid_status", "NUL");
		}
		rowData.put("machine_name", transaction.getSunSimulator().getName());
		rowData.put("operator_name", transaction.getUser().getUserId());
		LocalDateTime creationTime = transaction.getCreationTime();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
		String formattedCreationTime = creationTime.format(formatter);
		rowData.put("transaction_time", formattedCreationTime);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("row", Collections.singletonList(rowData));

		try {
			ObjectMapper objectMapper = new ObjectMapper();
			String jsonPayload = objectMapper.writeValueAsString(payload);
			log.debug("Prepared JSON payload: {}", jsonPayload);
			return jsonPayload;
		} catch (JsonProcessingException e) {
			log.error("Error while converting transaction data to JSON: ", e);
			throw new RuntimeException("Failed to prepare JSON payload", e);
		}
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