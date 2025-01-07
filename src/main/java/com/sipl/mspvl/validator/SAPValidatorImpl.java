package com.sipl.mspvl.validator;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sipl.mspvl.dao.entities.AuditEntity;
import com.sipl.mspvl.dao.entities.CommonInterface;
import com.sipl.mspvl.dao.entities.ErrorLogEntity;
import com.sipl.mspvl.dao.entities.RequestType;
import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.CommonInterfaceRepository;
import com.sipl.mspvl.dao.repositories.ErrorLogEntityRepository;
import com.sipl.mspvl.dao.repositories.RequestTypeRepository;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.enums.ErrorStatusCodes;
import com.sipl.mspvl.enums.ModeOfTransaction;
import com.sipl.mspvl.enums.RequestStatus;
import com.sipl.mspvl.enums.RequestTypeEnum;
import com.sipl.mspvl.mappers.ModuleScanResponseMapper;
import com.sipl.mspvl.mappers.TransactionMapper;
import com.sipl.mspvl.models.SunSimulatorModuleTransaction;
import com.sipl.mspvl.request.ModuleScanRequest;
import com.sipl.mspvl.response.InterfaceApiResponse;
import com.sipl.mspvl.response.ModuleScanApiResponse;
import com.sipl.mspvl.response.ModuleScanResponse;
import com.sipl.mspvl.response.SAPApiResponse;
import com.sipl.mspvl.utilites.IncomingMessageParser;
import com.sipl.mspvl.utilites.SolarInterfaceUtil;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SAPValidatorImpl implements SAPValidator {

	@Autowired
	private TransactionMapper transactionMapper;

	@Autowired
	private CommonInterfaceRepository commonInterfaceRepository;
	
	@Autowired
	private RequestTypeRepository requestTypeRepository;

	@Value("${folder.path}")
	private String baseFolder;

	@Value("${SAPUrl}")
	private String SAPUrl;

	@Value("${SAPUsername}")
	private String SAPUsername;

	@Value("${SAPPassword}")
	private String SAPPassword;

	@Value("${test.mock.api}")
	private boolean mockApi;

//	private final ConversionUtil conversionUtil;

	private final RestTemplate restTemplate;

	private final ErrorLogEntityRepository errorLogEntityRepository;

	private final ModuleScanResponseMapper moduleScanResponseMapper;
	
	private final TransactionRespository transactionRespository;
	
	private final IncomingMessageParser incomingMessageParser;

	public SAPValidatorImpl(IncomingMessageParser incomingMessageParser,@Qualifier("sapRestTemplate") RestTemplate restTemplate,
			ErrorLogEntityRepository interfaceErrorLogEntityRepository,
			ModuleScanResponseMapper moduleScanResponseMapper, TransactionRespository transactionRespository) {
		this.incomingMessageParser = incomingMessageParser;
		this.restTemplate = restTemplate;
		this.errorLogEntityRepository = interfaceErrorLogEntityRepository;
		this.moduleScanResponseMapper = moduleScanResponseMapper;
		this.transactionRespository = transactionRespository;
	}

	@Override  
	public Optional<ModuleScanApiResponse> validateSAPDetails(SunSimulatorModuleTransaction sunSimulatorModuleTransaction,  
	        ModuleScanRequest moduleScanRequest) {  
	    try {  
	        log.info("Starting validation of SAP details for barcode: {}", sunSimulatorModuleTransaction.getBarcode());  
	        
	        final SAPApiResponse checkHUCreatedOrNotByCallingSAPApi = checkHUCreatedOrNotByCallingSAPApi(  
	                sunSimulatorModuleTransaction.getBarcode());  
	        
	        if (checkHUCreatedOrNotByCallingSAPApi == null) {  
	            log.warn("SAP API response is null for barcode: {}", sunSimulatorModuleTransaction.getBarcode());  
	            return  Optional.of(new ModuleScanApiResponse(null, HttpStatus.SERVICE_UNAVAILABLE,
						"SAP application is down or delayed response from SAP", true));
	        }  
	        
			if (checkHUCreatedOrNotByCallingSAPApi.getD().getMsg() != null
					&& checkHUCreatedOrNotByCallingSAPApi.getD().getMsg().length() != 0) {
	            log.info("Received message from SAP: {}", checkHUCreatedOrNotByCallingSAPApi.getD().getMsg());  

	            final Transaction transactionMappedFromSunSimTransaction = transactionMapper  
	                    .mapSunSimulatorModuleTransactionToTransaction(sunSimulatorModuleTransaction.getBarcode());  
	            transactionMappedFromSunSimTransaction.setUser(new User (moduleScanRequest.getUserId()));  
	            transactionMappedFromSunSimTransaction.setOfflineGradingTime(moduleScanRequest.getOfflineGradingTime());  

	            if (sunSimulatorModuleTransaction.getSunSimulatorId() == 0) {  
	                log.info("SunSimulatorId is 0 for barcode: {}, setting rejection remark.", sunSimulatorModuleTransaction.getBarcode());  
	                transactionMappedFromSunSimTransaction.setSunSimulator(null);  
	                transactionMappedFromSunSimTransaction.setRejectionRemark("Module Serial Number is not present in SunSimulator");  
	                transactionMappedFromSunSimTransaction.setIsCompleted(false);  
	            } else {  
	                log.info("Mapping SunSimulator with ID: {}", sunSimulatorModuleTransaction.getSunSimulatorId());  
	                transactionMappedFromSunSimTransaction.setSunSimulator(new SunSimulator(sunSimulatorModuleTransaction.getSunSimulatorId()));  
	                transactionMappedFromSunSimTransaction.setIsCompleted(true);  
	            }  

	            transactionMappedFromSunSimTransaction.setIsTableUpdated(false);  
	            transactionMappedFromSunSimTransaction.setCreationTime(LocalDateTime.now());  
	            transactionMappedFromSunSimTransaction.setRejectionRemark("HU is already assigned ");  
	            transactionMappedFromSunSimTransaction.setModeOfTransaction(moduleScanRequest.getModeOfTransaction());  

	            if (moduleScanRequest.getModeOfTransaction().equals(ModeOfTransaction.OFFLINE.getModeOfTransaction())) {  
	                final Transaction savedTransaction = transactionRespository.save(transactionMappedFromSunSimTransaction);  
	                log.info("Transaction saved to DB: {}", savedTransaction.getId());  
	                final ModuleScanResponse moduleScanResponse = moduleScanResponseMapper.mapTransactionToModuleScanResponse(savedTransaction);  
	                moduleScanResponse.setModuleLineName(moduleScanRequest.getModuleLineName());  
	                log.info("Returning response for offline transaction: {}", moduleScanResponse);  
	                return Optional.of(new ModuleScanApiResponse(moduleScanResponse, HttpStatus.ALREADY_REPORTED,  
	                        "HU already created", true));  
	            }  
	            log.info("Returning response: HU already created for barcode: {}", sunSimulatorModuleTransaction.getBarcode());  
	            return Optional.of(new ModuleScanApiResponse(null, HttpStatus.ALREADY_REPORTED, "HU already created", true));  
	        }  
	    } catch (Exception e) {  
	        log.error("Error while validating SAP details for barcode: {}. Error: {}", sunSimulatorModuleTransaction.getBarcode(), e.getMessage(), e);  
	        return Optional.of(new ModuleScanApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR,  
	                "Error while calling SAP API", true));  
	    }  
	    log.info("No valid response received for barcode: {}", sunSimulatorModuleTransaction.getBarcode());  
	    return Optional.empty();   
	}  

	private SAPApiResponse checkHUCreatedOrNotByCallingSAPApi(String barcode) throws JsonProcessingException {  
		CommonInterface commonInterface = new CommonInterface();  
		ErrorLogEntity errorLogEntity = new ErrorLogEntity();  
	    try {  
	        log.info("GradingUiFacadeService :: checkHUCreatedOrNotByCallingSAPApi:: Start :: Barcode: {}", barcode);  
//	        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();  
//	        factory.setConnectTimeout(3000);
//	        factory.setReadTimeout(3000); 
	        String sapCallingURL;  
	        if (!mockApi) {  
	            sapCallingURL = SAPUrl.concat("('" + barcode + "')" + "?$format=json");  
	        } else {  
	            sapCallingURL = "https://solar.app.surajinformatics.in/sap-mock-api/sap/opu/odata/sap/ZPP_HU_ASSG_SUN_SIM_SRV/Get_HUDetailSet/" + barcode;  
	        }  
	        log.info("SAP Calling URL: {}", sapCallingURL);  
	        log.info("Registering Interface Information");  
	        commonInterface.setRequestUrl(sapCallingURL);  
	        commonInterface.setRequestType(checkRequestTypeExist(RequestTypeEnum.SAP_HU_API_CALL.getRequestTypeId()));
	        commonInterface = registerInterfaceInformationForSAP(commonInterface);  
	        commonInterface.setBarcode(barcode);
	        log.info("Getting response from SAP");  
	        ResponseEntity<SAPApiResponse> apiResponse = restTemplate.exchange(sapCallingURL, HttpMethod.GET, null, SAPApiResponse.class);  
	        
	        if (apiResponse != null && apiResponse.getBody().getD().get__metadata() != null) {  
	            log.info("Received valid response from SAP: {}", apiResponse.getBody());  
	            commonInterface.setResponseObject(incomingMessageParser.parseObjectToJsonString(apiResponse.getBody().getD()));  
	            commonInterface.setResponseTimestamp(LocalDateTime.now());  
	            commonInterface.setStatus(RequestStatus.SUCCESSFUL);  
	            commonInterfaceRepository.save(commonInterface);  
	            return apiResponse.getBody();  
	        } else {  
	            log.warn("Invalid response received from SAP: {}", apiResponse);  
	            commonInterface.setResponseObject(incomingMessageParser.parseObjectToJsonString(apiResponse.getBody().getD()));  
	            commonInterface.setResponseTimestamp(LocalDateTime.now());  
	            commonInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);  
	            commonInterfaceRepository.save(commonInterface);  
	            return apiResponse.getBody(); // Return null if the response is not valid  
	        }  
	    } catch (RestClientException ve) {  
	        log.error("SAP API Not Reachable: {} ", ve.getMessage(), ve);  
	        handleExceptionForSap(commonInterface, errorLogEntity, ve, HttpStatus.SERVICE_UNAVAILABLE, ErrorStatusCodes.SERVICE_NOT_AVIALABLE);  
	        commonInterface.setResponseObject(incomingMessageParser.parseObjectToJsonString(ve));  
	        commonInterface.setResponseTimestamp(LocalDateTime.now());  
	        commonInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);  
	    }  catch (Exception e) {
			log.error("An unexpected error occurred while calling SAP API: {}", e.getMessage(), e);
			handleExceptionForSap(commonInterface, errorLogEntity, e, HttpStatus.INTERNAL_SERVER_ERROR,
					ErrorStatusCodes.UNKNOWN_ERROR);
			commonInterface.setResponseObject(incomingMessageParser.parseObjectToJsonString(e));
			commonInterface.setResponseTimestamp(LocalDateTime.now());
			commonInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);
		}
		commonInterfaceRepository.save(commonInterface);
		return null;
	}

	private RequestType checkRequestTypeExist(int requestTypeId) {
		return requestTypeRepository.findByRequestTypeId(requestTypeId)
				.orElseThrow(() -> new EntityNotFoundException("RequestType with ID " + requestTypeId + " not found"));
	}

	private InterfaceApiResponse handleExceptionForSap(CommonInterface simulatorInterface,
			ErrorLogEntity errorLogEntity, Exception ex, HttpStatus statusCode,
			ErrorStatusCodes errorCode) {
		log.info("Handling Exception");
		InterfaceApiResponse interfaceApiResponse = new InterfaceApiResponse(statusCode, ex.getMessage(), true);
		logErrorForSap(errorLogEntity, simulatorInterface.getRequestId(), ex, errorCode);
		List<ErrorLogEntity> errorLogEntities = Collections.singletonList(errorLogEntity);
		simulatorInterface.setErrorLogEntityIds(errorLogEntities);
		return interfaceApiResponse;
	}

	private void logErrorForSap(ErrorLogEntity errorLogEntity, String requestId, Exception ex,
			ErrorStatusCodes errorCode) {
		log.info("Logging Error");
		errorLogEntity.setMessage(ex.getMessage());
		errorLogEntity.setRequestId(requestId);
		errorLogEntity.setStackTrace(incomingMessageParser.convertStackTraceAsString(ex));
		errorLogEntity.setErrorStatusCode(errorCode);
		errorLogEntity.setClassName(this.getClass().getSimpleName());
		SolarInterfaceUtil.setAuditFieldsForSAP(errorLogEntity);
		errorLogEntityRepository.save(errorLogEntity);
		CommonInterface commonInterface = new CommonInterface();
		List<ErrorLogEntity> errorLogEntities = Collections.singletonList(errorLogEntity);
		commonInterface.setErrorLogEntityIds(errorLogEntities);

	}
	private CommonInterface registerInterfaceInformationForSAP(CommonInterface commonInterface) throws JsonProcessingException {
		log.info("Registering Interface Information");
		commonInterface.setRequestObject(incomingMessageParser.parseObjectToJsonString(commonInterface.getRequestUrl()));
		commonInterface.setStatus(RequestStatus.REQUEST_RECEIVED);
		commonInterface.setClassName(this.getClass().getSimpleName());
		commonInterface.setRequestId(SolarInterfaceUtil.generateRequestId("SE"));
		setAuditFieldsForSAP(commonInterface);
		return commonInterfaceRepository.save(commonInterface);
	}

	private void setAuditFieldsForSAP(CommonInterface commonInterface) {
		AuditEntity auditEntity = new AuditEntity();
		SolarInterfaceUtil.setAuditFields(auditEntity);
		commonInterface.setAuditEntity(auditEntity);
	}
}

