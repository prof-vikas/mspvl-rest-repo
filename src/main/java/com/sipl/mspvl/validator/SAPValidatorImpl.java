package com.sipl.mspvl.validator;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sipl.mspvl.config.LogThirdPartyApiCall;
import com.sipl.mspvl.dao.entities.AuditEntity;
import com.sipl.mspvl.dao.entities.SAPInterface;
import com.sipl.mspvl.dao.entities.SAPInterfaceErrorLogEntity;
import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.SAPInterfaceErrorLogEntityRepository;
import com.sipl.mspvl.dao.repositories.SAPInterfaceRepository;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.enums.ErrorStatusCodes;
import com.sipl.mspvl.enums.ModeOfTransaction;
import com.sipl.mspvl.enums.RequestStatus;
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
	private SAPInterfaceRepository sapInterfaceRepository;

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

	private final SAPInterfaceErrorLogEntityRepository interfaceErrorLogEntityRepository;

	private final ModuleScanResponseMapper moduleScanResponseMapper;
	
	private final TransactionRespository transactionRespository;
	
	private final IncomingMessageParser incomingMessageParser;

	public SAPValidatorImpl(IncomingMessageParser incomingMessageParser, RestTemplate restTemplate,
			SAPInterfaceErrorLogEntityRepository interfaceErrorLogEntityRepository,
			ModuleScanResponseMapper moduleScanResponseMapper, TransactionRespository transactionRespository) {
		this.incomingMessageParser = incomingMessageParser;
		this.restTemplate = restTemplate;
		this.interfaceErrorLogEntityRepository = interfaceErrorLogEntityRepository;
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

	@LogThirdPartyApiCall
	private SAPApiResponse checkHUCreatedOrNotByCallingSAPApi(String barcode) throws JsonProcessingException {  
	    SAPInterface sapInterface = new SAPInterface();  
	    SAPInterfaceErrorLogEntity errorLogEntity = new SAPInterfaceErrorLogEntity();  
	    try {  
	        log.info("GradingUiFacadeService :: checkHUCreatedOrNotByCallingSAPApi:: Start :: Barcode: {}", barcode);  
	        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();  
	        factory.setConnectTimeout(3000);
	        factory.setReadTimeout(3000); 
	        String sapCallingURL;  
	        if (!mockApi) {  
                restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor(SAPUsername, SAPPassword));  
	            sapCallingURL = SAPUrl.concat("('" + barcode + "')" + "?$format=json");  
	        } else {  
	            sapCallingURL = "https://solar.app.surajinformatics.in/sap-mock-api/sap/opu/odata/sap/ZPP_HU_ASSG_SUN_SIM_SRV/Get_HUDetailSet/" + barcode;  
	        }  
	        log.info("SAP Calling URL: {}", sapCallingURL);  
	        log.info("Registering Interface Information");  
	        sapInterface.setRequestUrl(sapCallingURL);  
	        sapInterface = registerInterfaceInformationForSAP(sapInterface);  
	        log.info("Getting response from SAP");  
	        ResponseEntity<SAPApiResponse> apiResponse = restTemplate.exchange(sapCallingURL, HttpMethod.GET, null, SAPApiResponse.class);  
	        
	        if (apiResponse != null && apiResponse.getBody().getD().get__metadata() != null) {  
	            log.info("Received valid response from SAP: {}", apiResponse.getBody());  
	            sapInterface.setResponseObject(incomingMessageParser.parseObjectToJsonString(apiResponse.getBody().getD()));  
	            sapInterface.setResponseTimestamp(LocalDateTime.now());  
	            sapInterface.setStatus(RequestStatus.SUCCESSFUL);  
	            sapInterfaceRepository.save(sapInterface);  
	            return apiResponse.getBody();  
	        } else {  
	            log.warn("Invalid response received from SAP: {}", apiResponse);  
	            sapInterface.setResponseObject(incomingMessageParser.parseObjectToJsonString(apiResponse.getBody().getD()));  
	            sapInterface.setResponseTimestamp(LocalDateTime.now());  
	            sapInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);  
	            sapInterfaceRepository.save(sapInterface);  
	            return apiResponse.getBody(); // Return null if the response is not valid  
	        }  
	    } catch (RestClientException ve) {  
	        log.error("SAP API Not Reachable: {} ", ve.getMessage(), ve);  
	        handleExceptionForSap(sapInterface, errorLogEntity, ve, HttpStatus.SERVICE_UNAVAILABLE, ErrorStatusCodes.SERVICE_NOT_AVIALABLE);  
	        sapInterface.setResponseObject(incomingMessageParser.parseObjectToJsonString(ve));  
	        sapInterface.setResponseTimestamp(LocalDateTime.now());  
	        sapInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);  
	    }  catch (Exception e) {
			log.error("An unexpected error occurred while calling SAP API: {}", e.getMessage(), e);
			handleExceptionForSap(sapInterface, errorLogEntity, e, HttpStatus.INTERNAL_SERVER_ERROR,
					ErrorStatusCodes.UNKNOWN_ERROR);
			sapInterface.setResponseObject(incomingMessageParser.parseObjectToJsonString(e));
			sapInterface.setResponseTimestamp(LocalDateTime.now());
			sapInterface.setStatus(RequestStatus.EXCEPTION_OCCURRED);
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
		errorLogEntity.setStackTrace(incomingMessageParser.convertStackTraceAsString(ex));
		errorLogEntity.setErrorStatusCode(errorCode);
		errorLogEntity.setClassName(this.getClass().getSimpleName());
		SolarInterfaceUtil.setAuditFieldsForSAP(errorLogEntity);
		interfaceErrorLogEntityRepository.save(errorLogEntity);
		SAPInterface sapInterface = new SAPInterface();
		List<SAPInterfaceErrorLogEntity> errorLogEntities = Collections.singletonList(errorLogEntity);
		sapInterface.setSAPInterfaceErrorLogEntityIds(errorLogEntities);

	}
	private SAPInterface registerInterfaceInformationForSAP(SAPInterface sapInterface) throws JsonProcessingException {
		log.info("Registering Interface Information");
		sapInterface.setRequestObject(incomingMessageParser.parseObjectToJsonString(sapInterface.getRequestUrl()));
		sapInterface.setStatus(RequestStatus.REQUEST_RECEIVED);
		sapInterface.setClassName(this.getClass().getSimpleName());
		sapInterface.setRequestId(SolarInterfaceUtil.generateRequestId("SE"));
		setAuditFieldsForSAP(sapInterface);
		return sapInterfaceRepository.save(sapInterface);
	}

	private void setAuditFieldsForSAP(SAPInterface sapInterface) {
		AuditEntity auditEntity = new AuditEntity();
		SolarInterfaceUtil.setAuditFields(auditEntity);
		sapInterface.setAuditEntity(auditEntity);
	}
}

