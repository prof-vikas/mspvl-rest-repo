package com.sipl.mspvl.facade.service;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sipl.mspvl.config.ThresholdParamtersConfig;
import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dao.entities.Grade;
import com.sipl.mspvl.dao.entities.RfidModuleStatus;
import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.entities.ThresholdParameter;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.entities.VisualDefectCode;
import com.sipl.mspvl.dao.repositories.GlobalThresholdParameterRepository;
import com.sipl.mspvl.dao.repositories.GradeRespository;
import com.sipl.mspvl.dao.repositories.RfidModuleStatusRepository;
import com.sipl.mspvl.dao.repositories.SunSimulatorRespository;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.dao.service.sp.StoredProcedureService;
import com.sipl.mspvl.dtos.TransactionDto;
import com.sipl.mspvl.dtos.TransactionForBarcodeScanPage;
import com.sipl.mspvl.exception.SunSimualtorOfflineException;
import com.sipl.mspvl.mappers.ModuleScanResponseMapper;
import com.sipl.mspvl.mappers.TransactionMapper;
import com.sipl.mspvl.models.SunSimulatorModuleTransaction;
import com.sipl.mspvl.request.GradingSubmitRequest;
import com.sipl.mspvl.request.ModuleScanRequest;
import com.sipl.mspvl.response.GradingSubmitApiResponse;
import com.sipl.mspvl.response.ModuleScanApiResponse;
import com.sipl.mspvl.response.ModuleScanResponse;
import com.sipl.mspvl.response.TransactionApiResponse;
import com.sipl.mspvl.response.TransactionForBarcodeScanPageApiResponse;
import com.sipl.mspvl.response.TransactionPageApiResponse;
import com.sipl.mspvl.validator.framework.IPostSunSimValidator;
import com.sipl.mspvl.validator.framework.IPreSunSimValidator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class GradingUiFacadeService {
	private static DecimalFormat df = new DecimalFormat("0.00");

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

	@Value("${isTechnologyWattageThresholdFlag}")
	private boolean isTechnologyWattageThresholdFlag;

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

	private Optional<SunSimulatorModuleTransaction> fetchLatestSunSimulatorTransactionforBarcode(
			ModuleScanRequest moduleScanRequest) throws SunSimualtorOfflineException {
		log.info("<<start>>fetchLatestSunSimulatorTransactionforBarcode<<start>>");
		log.debug("fetchLatestSunSimulatorTransactionforBarcode for scan request: : " + moduleScanRequest);
		final List<SunSimulator> sunSimulatorsList = (List<SunSimulator>) sunSimulatorRespository
				.getSunSimulatorsByModuleLineId(moduleScanRequest.getModuleLineId());
		log.info("Sun Simualtor list for module line: " + moduleScanRequest.getModuleLineId() + ", respone: "
				+ sunSimulatorsList);
		final List<SunSimulatorModuleTransaction> sunSimulatorModuleTransactionList = new ArrayList<>();
		final List<String> listOfOfflineSunSimulators = new ArrayList<>();
		for (final SunSimulator sunSimulator : sunSimulatorsList) {
			try {
				if (sunSimulator.isSunSimulatorOnline()) {
					log.info("Calling stored procedure with ModuleSerialNumber: "
							+ moduleScanRequest.getModuleSerialNumber() + ", SunSimulatorServerName: "
							+ sunSimulator.getServerName());
					final SunSimulatorModuleTransaction sunSimulatorModuleTransaction = storedProcedureService
							.getModuleTranscationForServer(moduleScanRequest.getModuleSerialNumber(),
									sunSimulator.getServerName());
					log.debug("Response from SP: " + sunSimulatorModuleTransaction);
					if (null != sunSimulatorModuleTransaction) {
						sunSimulatorModuleTransaction.setSunSimulatorName(sunSimulator.getName());
						sunSimulatorModuleTransaction.setSunSimulatorId(sunSimulator.getId());
						sunSimulatorModuleTransactionList.add(sunSimulatorModuleTransaction);
						log.debug(
								"Sun Simulator Module Transaction added to the list: " + sunSimulatorModuleTransaction);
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
		if (listOfOfflineSunSimulators.size() > 1)
			throw new SunSimualtorOfflineException("Sun Simulators " + listOfOfflineSunSimulators.get(0) + " and "
					+ listOfOfflineSunSimulators.get(1) + " are both offline");

		final Optional<SunSimulatorModuleTransaction> latestSunSimualtorTransaction = sunSimulatorModuleTransactionList
				.stream().max((transaction1, transaction2) -> transaction1.getCreationTime()
						.compareTo(transaction2.getCreationTime()));
		log.debug("Latest sun simulator transaction (optional): " + latestSunSimualtorTransaction);
		return latestSunSimualtorTransaction;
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
			SunSimulatorModuleTransaction latestSunSimulatorModuleTransaction, int userId) {
		log.info("<<start>>validateAndSaveModuleTransaction<<start>>");
		log.debug("In method validateAndSaveModuleTransaction" + latestSunSimulatorModuleTransaction + userId);
		final Transaction transactionMappedFromSunSimTransaction = transactionMapper
				.mapSunSimulatorModuleTransactionToTransaction(latestSunSimulatorModuleTransaction);
		log.info("Transaction Id Is " + transactionMappedFromSunSimTransaction.getId());
		log.info("SunsimPk is " + transactionMappedFromSunSimTransaction.getSunSimPk());
		transactionMappedFromSunSimTransaction.setUser(new User(userId));
		transactionMappedFromSunSimTransaction
				.setSunSimulator(new SunSimulator(latestSunSimulatorModuleTransaction.getSunSimulatorId()));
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
		updateTransactionWithValidationRemarks(transactionMappedFromSunSimTransaction);
		transactionMappedFromSunSimTransaction
				.setClassLabel(addingSpaceInClassLabel(latestSunSimulatorModuleTransaction.getClassLabel()));
		transactionMappedFromSunSimTransaction
				.setClassDescription(addingSpaceInClassLabel(latestSunSimulatorModuleTransaction.getClassLabel()));
		log.info("Inserting transaction to DB");
		final Transaction savedTransaction = transactionRespository.save(transactionMappedFromSunSimTransaction);
		log.debug("Transaction saved to DB: " + savedTransaction);
		final ModuleScanResponse moduleScanResponse = moduleScanResponseMapper
				.mapTransactionToModuleScanResponse(savedTransaction);
		moduleScanResponse.setSunSimulatorName(latestSunSimulatorModuleTransaction.getSunSimulatorName());
		log.debug("Sending moduleScanResponse: " + moduleScanResponse);
		log.info("<<end>>validateAndSaveModuleTransaction<<end>>");
		return moduleScanResponse;
	}

	private void saveFailedRFIDTransaction(ModuleScanRequest moduleScanRequest, String rejectionRemark) {
		try {
			log.info("<<start>>saveFailedRFIDTransaction<<start>>");
			final Transaction failedTransaction = new Transaction();
			failedTransaction.setBarcode(moduleScanRequest.getModuleSerialNumber());
			failedTransaction.setUser(new User(moduleScanRequest.getUserId()));
			failedTransaction.setIsCompleted(false);
			failedTransaction.setIsTableUpdated(false);
			failedTransaction.setCreationTime(LocalDateTime.now());
			failedTransaction.setIsReviewed(false);
			failedTransaction.setIsApprovedByAdmin(false);
			failedTransaction.setRejectionRemark(rejectionRemark);
			failedTransaction.setIsRejected(true);
			failedTransaction.setIsRfidSet(true);
			final Transaction savedTransaction = transactionRespository.save(failedTransaction);
			log.debug("Transaction added successfully: " + savedTransaction);
		} catch (final Exception e) {
			log.error("Exception in saveFailedRFIDTransaction: ", e);
		}
		log.info("<<end>>saveFailedRFIDTransaction<<end>>");
	}

	@Transactional
	public ModuleScanApiResponse scanModuleSerialNumber(ModuleScanRequest moduleScanRequest) {
		log.info("In method scanModuleSerialNumber");
		try {
			log.debug("scanModuleSerialNumber endpoint with request: " + moduleScanRequest);
			log.info("scanModuleSerialNumber" + moduleScanRequest.getModuleSerialNumber());
			LocalDateTime startTime = LocalDateTime.now();
			log.info("scanModuleSerialNumber Endpoint Started at " + startTime);
			SunSimulatorModuleTransaction latestSunSimulatorModuleTransaction = null;
			RfidModuleStatus rfidModuleStatus = rfidModuleStatusRepository.getRfidStatusDetails();
			final Optional<SunSimulatorModuleTransaction> latestOptionalSunSimulatorModuleTransaction = fetchLatestSunSimulatorTransactionforBarcode(
					moduleScanRequest);
			if (latestOptionalSunSimulatorModuleTransaction.isPresent()) {
				latestSunSimulatorModuleTransaction = latestOptionalSunSimulatorModuleTransaction.get();
				if (rfidModuleStatus.getRfidStatus() == true) {
					if (latestSunSimulatorModuleTransaction.getPMax() != null) {
						String convertedPmaxUptoTwoDecimal = convertSunSimulatorPmaxValueToTwoDecimal(
								latestSunSimulatorModuleTransaction.getPMax());
						String rejectionRemark = solarRFIDValidator.validate(moduleScanRequest,
								convertedPmaxUptoTwoDecimal);
						if (rejectionRemark != null) {
							saveFailedRFIDTransaction(moduleScanRequest, rejectionRemark);
							return new ModuleScanApiResponse(null, HttpStatus.NOT_FOUND, rejectionRemark, true);
						}
					} else {
						String pmaxNotFound = "PMax value not Found in SunSimulator "
								+ latestSunSimulatorModuleTransaction.getSunSimulatorName();
						saveFailedRFIDTransaction(moduleScanRequest, pmaxNotFound);
						return new ModuleScanApiResponse(null, HttpStatus.NOT_FOUND, pmaxNotFound, true);
					}
				}
				log.info("Sun simulator transaction found: " + latestSunSimulatorModuleTransaction.getId());
				final ModuleScanResponse moduleScanResponse = validateAndSaveModuleTransaction(
						latestSunSimulatorModuleTransaction, moduleScanRequest.getUserId());
				if (null != moduleScanResponse) {
					moduleScanResponse.setModuleLineName(moduleScanRequest.getModuleLineName());
					final ModuleScanApiResponse moduleScanApiResponse = new ModuleScanApiResponse(moduleScanResponse,
							HttpStatus.OK, "Module transaction found", false);
					LocalDateTime endTime = LocalDateTime.now();
					long diff = ChronoUnit.MILLIS.between(startTime, endTime);
					log.info(diff + " s :<<end>>scanModuleSerialNumber<<end>>");
					log.debug("Sending response for module scan request: " + moduleScanApiResponse);
					return moduleScanApiResponse;
				}
			}
		} catch (final SunSimualtorOfflineException ssoe) {
			log.error("SunSimualtorOfflineException in scanModuleSerialNumber: ", ssoe);
			return new ModuleScanApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, ssoe.getMessage(), true);
		} catch (final Exception e) {
			log.error("Exception in scanModuleSerialNumber: ", e);
		}
		log.debug("Module transaction not found for reuquest: " + moduleScanRequest);
		return new ModuleScanApiResponse(null, HttpStatus.NOT_FOUND, "Module transaction not found", true);
	}

	@Transactional
	public GradingSubmitApiResponse submitGradingInput(GradingSubmitRequest gradingSubmitRequest) {
		log.info("<<start>>submitGradingInput<<start>>");
		try {
			log.debug("Grading submit post request: " + gradingSubmitRequest);
			log.debug("getModuleSerialNumber" + gradingSubmitRequest.getModuleSerialNumber());
			LocalDateTime startTime = LocalDateTime.now();
			log.info("scanModuleSerialNumber Endpoint Started at " + startTime);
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
				log.debug("Transaction updated, sending response: " + gradingSubmitApiResponse);
				LocalDateTime endTime = LocalDateTime.now();
				long diff = ChronoUnit.MILLIS.between(startTime, endTime);
				log.info(diff + " s :<<end>>scanModuleSerialNumber<<end>>");
				log.info("<<end>>submitGradingInput<<end>>");
				return gradingSubmitApiResponse;
			} else {
				final GradingSubmitApiResponse gradingSubmitApiResponse = new GradingSubmitApiResponse(
						gradingSubmitRequest.getModuleSerialNumber(), HttpStatus.NOT_MODIFIED,
						"Transaction Not Updated", true);
				return gradingSubmitApiResponse;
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
			log.debug("updateRejectedTransaction: " + gradingSubmitRequest);
			log.debug("updateRejectedTransaction" + gradingSubmitRequest.getModuleSerialNumber());
			LocalDateTime startTime = LocalDateTime.now();
			log.info("updateRejectedTransaction Endpoint Started at " + startTime);
			final Optional<Transaction> rejectedTransactionsFetchFromDb = transactionRespository
					.findById(gradingSubmitRequest.getTransactionId());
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
				} else {
					rejectedTransactionFetchedFromDb.setGrade(gradeRespository.getFailedGradeName());
				}

				final Transaction transactionSaveTodb = transactionRespository.save(rejectedTransactionFetchedFromDb);
				log.debug("Rejected Transaction updated to Db" + transactionSaveTodb);
				LocalDateTime endTime = LocalDateTime.now();
				long diff = ChronoUnit.MILLIS.between(startTime, endTime);
				log.info(diff + " s :<<end>>updateRejectedTransaction<<end>>");
				log.info("<<end>>updateRejectedTransaction<<end>>");
				return new GradingSubmitApiResponse(null, HttpStatus.OK, "Rejected Transaction updated", false);
			}
		} catch (final Exception e) {
			log.error("Exception in updateRejectedTransaction: ", e);
		}

		log.debug("Rejected transaction not found for request: " + gradingSubmitRequest);
		return new GradingSubmitApiResponse(null, HttpStatus.NOT_FOUND, "Rejected Transaction Not updated successfully",
				true);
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
		long diff = ChronoUnit.MILLIS.between(startTime, endTime);
		log.info(diff + " s :<<end>>getLatestTransactionBasedOnBarcodeNo<<end>>");
		return new TransactionApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", true);
	}

	public TransactionPageApiResponse getAllPerviousTransactionBasedOnBarcodeNo(String barcode, Optional<Integer> page,
			Optional<Integer> size) {
		log.info("<<start>>getAllPerviousTransactionBasedOnBarcodeNo<<start>>");
		LocalDateTime startTime = LocalDateTime.now();
		log.info("Endpoint Started at " + startTime);
		try {
			Page<Transaction> transactionFetchedFromDb = transactionRespository
					.findAllPreviousTransactionBasedOnInputField(barcode,
							PageRequest.of(page.orElse(0), size.orElse(5)));
			if (transactionFetchedFromDb != null && transactionFetchedFromDb.getSize() > 0) {
				log.info("Transactions Fetched From DB ---->" + transactionFetchedFromDb.getSize());
				Page<TransactionDto> transactionsToBeSendToUI = transactionMapper
						.mapTransactionToTransactionDto(transactionFetchedFromDb);
				LocalDateTime endTime = LocalDateTime.now();
				long diff = ChronoUnit.MILLIS.between(startTime, endTime);
				log.info(diff + " s :<<end>>getAllPerviousTransactionBasedOnBarcodeNo<<end>>");
				return new TransactionPageApiResponse(transactionsToBeSendToUI, HttpStatus.FOUND,
						"Previous Transactions Found For this Module", false);
			} else {
				return new TransactionPageApiResponse(null, HttpStatus.NOT_FOUND,
						"Previous Transactions Not Found this Module", true);
			}
		} catch (Exception e) {
			log.error(" Exception In getAllPerviousTransactionBasedOnBarcodeNo ", e);
		}
		return new TransactionPageApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", true);
	}

	private String convertSunSimulatorPmaxValueToTwoDecimal(String pMax) {
		log.info("<<start>>convertSunSimulatorPmaxValueToTwoDecimal<<start>>");
		log.info("Value For Pmax From Sunsimulator is " + pMax);
		Double d = Double.valueOf(pMax);
		df.setRoundingMode(RoundingMode.DOWN);
		String twoDecimalPoint = df.format(d);
		log.info("Converted Sunsiumlator Pmax Value upto two decimal " + twoDecimalPoint);
		log.info("<<end>>convertSunSimulatorPmaxValueToTwoDecimal<<end>>");
		return twoDecimalPoint;
	}
}