package com.sipl.mspvl.facade.service;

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
import com.sipl.mspvl.dao.repositories.WriterRecordRfidRepository;
import com.sipl.mspvl.dao.service.sp.StoredProcedureService;
import com.sipl.mspvl.dtos.TransactionDto;
import com.sipl.mspvl.dtos.TransactionForBarcodeScanPage;
import com.sipl.mspvl.exception.SunSimualtorOfflineException;
import com.sipl.mspvl.mappers.ModuleScanResponseMapper;
import com.sipl.mspvl.mappers.TransactionMapper;
import com.sipl.mspvl.models.RfidModuleTransaction;
import com.sipl.mspvl.models.SunSimulatorModuleTransaction;
import com.sipl.mspvl.request.GradingSubmitRequest;
import com.sipl.mspvl.request.ModuleScanRequest;
import com.sipl.mspvl.request.UpdateSunsimulatorProcessedFieldRequest;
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
	// private static DecimalFormat df = new DecimalFormat("0.00");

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

//	@Autowired
//	private TransactionForBarcodeScanPageMapper transactionForBarcodeScanPageMapper;

	@Autowired
	private ThresholdParamtersConfig thresholdParamtersConfig;

	@Autowired
	private TransactionEmailService transactionEmailService;

//	@Autowired
//	private ThresholdParameterMasterRepository thresholdParameterMasterRepository;

//	@Autowired
//	private ToleranceRepository toleranceRepository;

	@Autowired
	private WriterRecordRfidRepository writerRecordRfidRepository;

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

//    @Value("${aspvl.rfid.transaction}")
//    private String rejectionRemark;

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
			if (rfid_flag) {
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
		/*
		 * final List<Transaction> latestTransactionsFilteredByLineId =
		 * transactionRespository .getTopTransactionsFiltereByLineId(count, lineId);
		 * log.debug("Transactions fetched from DB: " +
		 * latestTransactionsFilteredByLineId); final
		 * List<TransactionForBarcodeScanPage> transactionForBarcodeScanPages =
		 * transactionForBarcodeScanPageMapper
		 * .mapTransactionsToTransactionForBarcodeScanPages(
		 * latestTransactionsFilteredByLineId); log.debug("Transactions mapped: " +
		 * transactionForBarcodeScanPages);
		 */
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
		if (rfid_flag == true)
			transactionMappedFromSunSimTransaction.setIsRfidSet(true);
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
			failedTransaction.setIsRfidSet(false);
			final Transaction savedTransaction = transactionRespository.save(failedTransaction);
			log.debug("Transaction added successfully: " + savedTransaction);
		} catch (final Exception e) {
			log.error("Exception in saveFailedRFIDTransaction: ", e);
		}
		log.info("<<end>>saveFailedRFIDTransaction<<end>>");
	}

	/*
	 * private boolean isThresholdParameterValid(float parameterThreshold, boolean
	 * shouldParamterBeLessThanThreshold, String parameterStringFromTransaction) {
	 * log.info("<<start>>In method isThresholdParameterValid<<start>>"); try { if
	 * (parameterStringFromTransaction != null &&
	 * !parameterStringFromTransaction.isEmpty()) { final float
	 * transactionParmaeterCastedToFloat =
	 * Float.valueOf(parameterStringFromTransaction); return
	 * shouldParamterBeLessThanThreshold ? transactionParmaeterCastedToFloat <
	 * parameterThreshold : transactionParmaeterCastedToFloat >= parameterThreshold;
	 * } } catch (final Exception e) {
	 * log.error("Exception in isThresholdParameterValid: ", e); } return false; }
	 */

	private String[] getSunSimulatorServerAndDbName(String sunsimulatorservername) {
		try {
			return sunsimulatorservername.split("\\.");

		} catch (Exception e) {
			log.error(" sunsimulatorservername " + sunsimulatorservername);
			log.error(" Exception In getServername ", e);
		}
		log.info("<<end>>getServername<<end>>");
		return null;
	}

	@Transactional
	public ModuleScanApiResponse scanModuleSerialNumber(ModuleScanRequest moduleScanRequest) {
		log.info("In method scanModuleSerialNumber");
		try {
			log.debug("scanModuleSerialNumber endpoint with request: " + moduleScanRequest);
			log.debug("getModuleSerialNumber" + moduleScanRequest.getModuleSerialNumber());
			SunSimulatorModuleTransaction latestSunSimulatorModuleTransaction = null;
			final List<String> listOfOfflineSunSimulators = new ArrayList<>();

//Create query which will fetch value of status 
			RfidModuleStatus rfidModuleStatus = rfidModuleStatusRepository.getRfidStatusDetails();
			if (rfidModuleStatus.getRfidStatus() == true) {
				String rejectionRemark = solarRFIDValidator.validate(moduleScanRequest);
				if (rejectionRemark != null) {
					saveFailedRFIDTransaction(moduleScanRequest, rejectionRemark);
					return new ModuleScanApiResponse(null, HttpStatus.NOT_FOUND, rejectionRemark, true);
				}
			}
			final Optional<SunSimulatorModuleTransaction> latestOptionalSunSimulatorModuleTransaction = fetchLatestSunSimulatorTransactionforBarcode(
					moduleScanRequest);
			if (latestOptionalSunSimulatorModuleTransaction.isPresent()) {
				final List<SunSimulator> sunSimulatorsList = (List<SunSimulator>) sunSimulatorRespository
						.getSunSimulatorsByModuleLineId(moduleScanRequest.getModuleLineId());
				ModuleScanApiResponse moduleScanApiResponse = null;
				for (final SunSimulator sunSimulator : sunSimulatorsList) {
					try {
						if (sunSimulator.isSunSimulatorOnline()) {
							latestSunSimulatorModuleTransaction = latestOptionalSunSimulatorModuleTransaction.get();
							final RfidModuleTransaction rfidModuleTransaction = storedProcedureService
									.getRfidModuleTranscationForServer(moduleScanRequest.getModuleSerialNumber(),
											sunSimulator.getServerName());
							log.info("Sun simulator transaction found: " + latestSunSimulatorModuleTransaction.getId());
							if (rfidModuleStatus.getRfidStatus() == true) {
								log.debug("rfidModuleTransaction.getPMax()" + rfidModuleTransaction.getPMax());
								log.debug("latestSunSimulatorModuleTransaction.getPMax()"
										+ latestSunSimulatorModuleTransaction.getPMax());
								if (rfidModuleTransaction.getPMax()
										.equals(latestSunSimulatorModuleTransaction.getPMax())) {
									moduleScanApiResponse = validateModuleTransaction(
											latestSunSimulatorModuleTransaction, moduleScanRequest);
								} else {
									String rejectionRemark = "Invalid Pmax value Coming From Sunsimulator "
											+ latestSunSimulatorModuleTransaction.getPMax();
									saveFailedRFIDTransaction(moduleScanRequest, rejectionRemark);
									return new ModuleScanApiResponse(null, HttpStatus.NOT_FOUND, "Invalid Pmax value",
											true);
								}
							} else {
								moduleScanApiResponse = validateModuleTransaction(latestSunSimulatorModuleTransaction,
										moduleScanRequest);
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
					throw new SunSimualtorOfflineException("Sun Simulators " + listOfOfflineSunSimulators.get(0)
							+ " and " + listOfOfflineSunSimulators.get(1) + " are both offline");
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

	private ModuleScanApiResponse validateModuleTransaction(
			SunSimulatorModuleTransaction latestSunSimulatorModuleTransaction, ModuleScanRequest moduleScanRequest) {
		final ModuleScanResponse moduleScanResponse = validateAndSaveModuleTransaction(
				latestSunSimulatorModuleTransaction, moduleScanRequest.getUserId());
		if (null != moduleScanResponse) {
			moduleScanResponse.setModuleLineName(moduleScanRequest.getModuleLineName());
			final ModuleScanApiResponse moduleScanApiResponse = new ModuleScanApiResponse(moduleScanResponse,
					HttpStatus.OK, "Module transaction found", false);
			log.debug("Sending response for module scan request: " + moduleScanApiResponse);
			return moduleScanApiResponse;
		}
		return null;
	}

	public GradingSubmitApiResponse submitGradingInput(GradingSubmitRequest gradingSubmitRequest) {
		log.debug("Grading submit post request: " + gradingSubmitRequest);
		log.info("<<start>>submitGradingInput<<start>>");
		try {
			final Optional<Transaction> optionalTransactionById = transactionRespository
					.findById(gradingSubmitRequest.getTransactionId());
			if (optionalTransactionById.isPresent()) {
				final Transaction transactionById = optionalTransactionById.get();

				Transaction gradeUpdatedTransactionFetchedFromDB = fetchLastGradeUpdatedTransactionBasedOnBarcode(
						gradingSubmitRequest.getModuleSerialNumber());

				if (gradeUpdatedTransactionFetchedFromDB != null) {
					log.info("Inside Grade Update clause");
					transactionById.setIsGradeUpdated(true);
				} else {
					transactionById.setIsGradeUpdated(false);
				}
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
				String[] serverDBNames = getSunSimulatorServerAndDbName(
						transactionById.getSunSimulator().getServerName());
				log.debug("Sunsimulator Server name and Sunsimulator db name is" + serverDBNames[0].trim() + " "
						+ serverDBNames[1].trim() + " PK " + transactionById.getSunSimPk());
				UpdateSunsimulatorProcessedFieldRequest updateSunsimulatorProcessedFieldRequest = new UpdateSunsimulatorProcessedFieldRequest(
						transactionById.getSunSimPk(), 1, serverDBNames[0].trim(), serverDBNames[1].trim());
				storedProcedureService.updateSunSimProcessedFlag(updateSunsimulatorProcessedFieldRequest);
				final GradingSubmitApiResponse gradingSubmitApiResponse = new GradingSubmitApiResponse(
						gradingSubmitRequest.getModuleSerialNumber(), HttpStatus.OK, "Transaction submitted", false);
				if (gradeUpdatedTransactionFetchedFromDB != null) {
					transactionEmailService.sendUpdatedGradeTransactionOnEmailInCSVformat(
							gradingSubmitRequest.getModuleSerialNumber());
				}
				log.debug("Transaction updated, sending response: " + gradingSubmitApiResponse);
				log.info("<<end>>submitGradingInput<<end>>");
				return gradingSubmitApiResponse;
				// Update Sun Sim Processed flag
			}
		} catch (final Exception e) {
			log.error("Exception in submitGradingInput: ", e);
		}
		log.info("Transaction not found for: " + gradingSubmitRequest);
		return new GradingSubmitApiResponse(gradingSubmitRequest.getModuleSerialNumber(), HttpStatus.NOT_FOUND,
				"Transaction not found", true);
	}

	private Transaction fetchLastGradeUpdatedTransactionBasedOnBarcode(String moduleSerialNumber) {
		// TODO Auto-generated method stub
		Optional<Transaction> getGradeUpdateTransaction = transactionRespository
				.findGradeUpdateTransactionBasedOnTransactionId(moduleSerialNumber);
		if (getGradeUpdateTransaction.isPresent()) {
			log.info("Inside Grade Update clause");
			final Transaction getGradeUpdateTransactionFetchFromDB = getGradeUpdateTransaction.get();

			return getGradeUpdateTransactionFetchFromDB;
		} else {
			log.info("No Grade Update Transaction Found for barcode "+moduleSerialNumber);
			return null;
		}
	}

	@Transactional
	public GradingSubmitApiResponse updateRejectedTransaction(GradingSubmitRequest gradingSubmitRequest) {
		log.info("<<start>>In method updateRejectedTransaction<<start>>");
		try {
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
				} else
					rejectedTransactionFetchedFromDb.setGrade(gradeRespository.getFailedGradeName());

				final Transaction transactionSaveTodb = transactionRespository.save(rejectedTransactionFetchedFromDb);

				if (rejectedTransactionFetchedFromDb.getIsApprovedByAdmin()) {
					String[] serverDBNames = getSunSimulatorServerAndDbName(
							rejectedTransactionFetchedFromDb.getSunSimulator().getServerName());
					log.debug("Sunsimulator Server name and Sunsimulator db name is" + serverDBNames[0].trim() + " "
							+ serverDBNames[1].trim() + " PK " + rejectedTransactionFetchedFromDb.getSunSimPk());
					UpdateSunsimulatorProcessedFieldRequest updateSunsimulatorProcessedFieldRequest = new UpdateSunsimulatorProcessedFieldRequest(
							rejectedTransactionFetchedFromDb.getSunSimPk(), 1, serverDBNames[0].trim(),
							serverDBNames[1].trim());
					storedProcedureService.updateSunSimProcessedFlag(updateSunsimulatorProcessedFieldRequest);
				}
				log.debug("Rejected Transaction updated to Db" + transactionSaveTodb);
				return new GradingSubmitApiResponse(null, HttpStatus.OK, "Rejected Transaction updated", false);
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

		// validateTransactionBasedOnOldThresholdValues(transactionToBeValidated,
		// rejectionRemark);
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

	/*
	 * private HashMap<String, Float> calculateLCLandUCLValue(float tolerance,
	 * ThresholdParameterMasters thresholdParameterMasters) {
	 * 
	 * float valueToCalculate = thresholdParameterMasters.getValue();
	 * 
	 * // if (thresholdParameterMasters.getKeyElement().equals(moduleEff)) { //
	 * valueToCalculate = thresholdParameterMasters.getValue() / 100;// // }
	 * 
	 * log.debug("Threshold value " + valueToCalculate); HashMap<String, Float>
	 * thresholdvalues = new HashMap<String, Float>(); Float
	 * lclValueBasedOnMeanValue = null; if
	 * (!thresholdParameterMasters.getKeyElement().equals(moduleEff)) {
	 * lclValueBasedOnMeanValue = valueToCalculate - ((tolerance / 100) *
	 * valueToCalculate); } else { lclValueBasedOnMeanValue =
	 * valueToCalculate;//0.2084 } // lclValueBasedOnMeanValue = //
	 * Float.parseFloat(df.format(lclValueBasedOnMeanValue));
	 * 
	 * Float uclValueBasedOnMeanValue = valueToCalculate + ((tolerance / 100) *
	 * valueToCalculate); // uclValueBasedOnMeanValue = //
	 * Float.parseFloat(df.format(uclValueBasedOnMeanValue));
	 * thresholdvalues.put("lclValueBasedOnMeanValue", lclValueBasedOnMeanValue);
	 * thresholdvalues.put("uclValueBasedOnMeanValue", uclValueBasedOnMeanValue);
	 * return thresholdvalues; }
	 * 
	 * private boolean isRejected(String thresholdElement, float tolerance,
	 * ThresholdParameterMasters thresholdParameterMasters) {
	 * log.info("<<start>>isRejected<<start>>"); boolean result = false;
	 * HashMap<String, Float> getThresholdvalues =
	 * calculateLCLandUCLValue(tolerance, thresholdParameterMasters); float
	 * lclValueBasedOnMeanValue =
	 * getThresholdvalues.get("lclValueBasedOnMeanValue");
	 * log.debug("LCL value  is " + lclValueBasedOnMeanValue); float
	 * uclValueBasedOnMeanValue =
	 * getThresholdvalues.get("uclValueBasedOnMeanValue");
	 * log.debug("UCL value  is " + uclValueBasedOnMeanValue); Float
	 * valueFromSunsimulator = Float.parseFloat(thresholdElement); if
	 * (valueFromSunsimulator < lclValueBasedOnMeanValue || valueFromSunsimulator >
	 * uclValueBasedOnMeanValue) result = true; log.debug("isRejected--> " +
	 * result); log.info("<<end>>isRejected<<end>>"); return result; }
	 * 
	 * private Integer getWattageFromClassLabel(String classLabel) {
	 * log.info("<<start>>getWattageFromClassLabel<<start>>");
	 * log.info(" Class Label is " + classLabel);
	 * 
	 * try { classLabel = classLabel.trim(); if (classLabel.contains("W") &&
	 * Character.isDigit(classLabel.charAt(0))) { int poistionOfW =
	 * classLabel.indexOf("W"); classLabel = classLabel.substring(0, poistionOfW);
	 * return Integer.parseInt(classLabel); } } catch (Exception e) {
	 * log.error(" Exception In getWattageFromClassLabel ", e); }
	 * log.info("<<end>>getWattageFromClassLabel<<end>>"); return null; }
	 * 
	 * private String getTechnologyFromClassLabel(String classLabel) {
	 * log.info("<<start>>getTechnologyFromClassLabel<<start>>");
	 * log.info(" ClassLabel is " + classLabel); try { classLabel =
	 * classLabel.trim(); if (classLabel != null && !classLabel.isEmpty() &&
	 * classLabel.contains(" ")) { classLabel = classLabel.trim(); String[]
	 * splitData = classLabel.split(" ", 2); String technology = splitData[1];
	 * return technology; } } catch (Exception e) {
	 * log.error(" Exception In getTechnologyFromClassLabel ", e); }
	 * log.info("<<end>>getTechnologyFromClassLabel<<end>>"); return null; }
	 */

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
		long diff = ChronoUnit.SECONDS.between(startTime, endTime);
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
				long diff = ChronoUnit.SECONDS.between(startTime, endTime);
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

	/*
	 * public String getBinFromclassLabel(String classLabel) {
	 * log.info("<<start>>getBinFromclassLabel<<start>>");
	 * log.info(" ClassLabel is " + classLabel); try { classLabel =
	 * classLabel.trim(); if (classLabel != null && !classLabel.isEmpty() &&
	 * classLabel.contains("W")) { classLabel = classLabel.trim(); int poistionOfW =
	 * classLabel.indexOf("W"); int poistionOfSpace = classLabel.indexOf(" ");
	 * String bin = classLabel.substring(poistionOfW + 1, poistionOfSpace); return
	 * bin; } } catch (Exception e) {
	 * log.error(" Exception In getBinFromclassLabel ", e); }
	 * log.info("<<end>>getBinFromclassLabel<<end>>"); return null; }
	 * 
	 * private void validateTransactionBasedOnToleranceAndMeanValue(
	 * List<ThresholdParameterMasters>
	 * thresholdValueFetchedBasedOnWattageAndTechnology, Transaction
	 * transactionToBeValidated, float tolerance, StringBuilder rejectionRemark) {
	 * log.info("<<start>>validateTransactionBasedOnToleranceAndMeanValue<<start>>")
	 * ; for (ThresholdParameterMasters thresholdParameterMasters :
	 * thresholdValueFetchedBasedOnWattageAndTechnology) { if
	 * (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(vmp) &&
	 * thresholdParameterMasters.getIsEnabled() &&
	 * isRejected((transactionToBeValidated.getVoltPMax()), tolerance,
	 * thresholdParameterMasters)) { rejectionRemark.append(", Invalid VMP: " +
	 * transactionToBeValidated.getVoltPMax());
	 * transactionToBeValidated.setIsRejected(true); } else if
	 * (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(imp) &&
	 * thresholdParameterMasters.getIsEnabled() &&
	 * isRejected((transactionToBeValidated.getCurrentPMax()), tolerance,
	 * thresholdParameterMasters)) { rejectionRemark.append(", Invalid IMP: " +
	 * transactionToBeValidated.getCurrentPMax());
	 * transactionToBeValidated.setIsRejected(true); } else if
	 * (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(voc) &&
	 * thresholdParameterMasters.getIsEnabled() &&
	 * isRejected(transactionToBeValidated.getVoc(), tolerance,
	 * thresholdParameterMasters)) { rejectionRemark.append(", Invalid VOC: " +
	 * transactionToBeValidated.getVoc());
	 * transactionToBeValidated.setIsRejected(true); } else if
	 * (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(isc) &&
	 * thresholdParameterMasters.getIsEnabled() &&
	 * isRejected(transactionToBeValidated.getIsc(), tolerance,
	 * thresholdParameterMasters)) { rejectionRemark.append(", Invalid Isc: " +
	 * transactionToBeValidated.getIsc());
	 * transactionToBeValidated.setIsRejected(true); } else if
	 * (thresholdParameterMasters.getKeyElement().equalsIgnoreCase(moduleEff) &&
	 * thresholdParameterMasters.getIsEnabled() && isRejected(
	 * transactionToBeValidated.getModuleEfficiency(), tolerance,
	 * thresholdParameterMasters)) {
	 * rejectionRemark.append(", Invalid ModuleEfficiency: " +
	 * transactionToBeValidated.getModuleEfficiency());
	 * transactionToBeValidated.setIsRejected(true);
	 * log.info("<<end>>validateTransactionBasedOnOldThresholdValues<<end>>"); } } }
	 * 
	 * private void
	 * validateTransactionBasedOnNewThresholdValuesAndTolerance(Transaction
	 * transactionToBeValidated, StringBuilder rejectionRemark) { log.info(
	 * "<<start>>validateTransactionBasedOnNewThresholdValuesAndTolerance<<start>>")
	 * ; // log.info("Class Description is " + //
	 * transactionToBeValidated.getClassDescription()); log.info("Class label is " +
	 * transactionToBeValidated.getClassLabel()); Integer wattage =
	 * getWattageFromClassLabel(transactionToBeValidated.getClassLabel());
	 * log.debug("Wattage fetched from Sunsimulator is: " + wattage); String
	 * technology =
	 * getTechnologyFromClassLabel(transactionToBeValidated.getClassLabel());
	 * log.debug("technology fetched from Sunsimulator is: " + technology); String
	 * bin = getBinFromclassLabel(transactionToBeValidated.getClassLabel());
	 * log.debug("bin fetched from ClassLabel is: " + bin);
	 * transactionToBeValidated.setBin(bin); if (wattage == null) {
	 * rejectionRemark.append( "Invalid Class(wattage) fetched from sunsimulator: "
	 * + transactionToBeValidated.getClassLabel());
	 * transactionToBeValidated.setIsRejected(true); } else if (technology == null
	 * || technology.isEmpty()) { rejectionRemark
	 * .append("Invalid Class(technology) fetched from sunsimulator: " +
	 * transactionToBeValidated.getClassLabel());
	 * transactionToBeValidated.setIsRejected(true); } else if (bin == null ||
	 * bin.isEmpty()) { rejectionRemark
	 * .append("Invalid Class(bin) fetched from sunsimulator: " +
	 * transactionToBeValidated.getClassLabel());
	 * transactionToBeValidated.setIsRejected(true); } else {
	 * List<ThresholdParameterMasters>
	 * thresholdValueFetchedBasedOnWattageAndTechnology =
	 * thresholdParameterMasterRepository .getActiveThresholdParameterValue(wattage,
	 * technology); if (thresholdValueFetchedBasedOnWattageAndTechnology != null &&
	 * thresholdValueFetchedBasedOnWattageAndTechnology.size() > 0) {
	 * transactionToBeValidated.setThresholdParameterMasters(
	 * thresholdValueFetchedBasedOnWattageAndTechnology); Tolerance
	 * getActiveToleranceFromDb = toleranceRepository.findActiveTolerance();
	 * transactionToBeValidated.setTolerance(getActiveToleranceFromDb);
	 * validateTransactionBasedOnToleranceAndMeanValue(
	 * thresholdValueFetchedBasedOnWattageAndTechnology, transactionToBeValidated,
	 * getActiveToleranceFromDb.getTolerance(), rejectionRemark); } else {
	 * rejectionRemark.append("Technology " + technology + " and wattage " + wattage
	 * + " Not found in WattageAndTechnologyMaster");
	 * transactionToBeValidated.setIsRejected(true); } log.info(
	 * "<<end>>validateTransactionBasedOnNewThresholdValuesAndTolerance<<end>>"); }
	 * }
	 * 
	 * private void validateTransactionBasedOnOldThresholdValues(Transaction
	 * transactionToBeValidated, StringBuilder rejectionRemark) {
	 * log.info("<<start>>validateTransactionBasedOnOldThresholdValues<<start>>");
	 * 
	 * log.debug("thresholdParamtersConfig.getFf() " +
	 * thresholdParamtersConfig.getFf());
	 * log.debug("transactionToBeValidated.getFf() " +
	 * transactionToBeValidated.getFf());
	 * log.debug("thresholdParamtersConfig.getFfLessThanThreshold() " +
	 * thresholdParamtersConfig.getFfLessThanThreshold());
	 * 
	 * log.debug("thresholdParamtersConfig.getRshunt() " +
	 * thresholdParamtersConfig.getRshunt());
	 * log.debug("transactionToBeValidated.getRshunt() " +
	 * transactionToBeValidated.getRshunt());
	 * log.debug("thresholdParamtersConfig.getRshuntLessThanThreshold() " +
	 * thresholdParamtersConfig.getRshuntLessThanThreshold());
	 * 
	 * log.debug("thresholdParamtersConfig.getRserie() " +
	 * thresholdParamtersConfig.getRseries());
	 * log.debug("transactionToBeValidated.getRserie() " +
	 * transactionToBeValidated.getRserie());
	 * log.debug("thresholdParamtersConfig.getRseriesLessThanThreshold() " +
	 * thresholdParamtersConfig.getRseriesLessThanThreshold());
	 * 
	 * log.debug("thresholdParamtersConfig.getModTemp() " +
	 * thresholdParamtersConfig.getModTemp());
	 * log.debug("transactionToBeValidated.getModTemp() " +
	 * transactionToBeValidated.getModTemp());
	 * log.debug("thresholdParamtersConfig.getModTempLessThanThreshold() " +
	 * thresholdParamtersConfig.getModTempLessThanThreshold());
	 * 
	 * log.debug("thresholdParamtersConfig.getAmbientTemp() " +
	 * thresholdParamtersConfig.getAmbientTemp());
	 * log.debug("transactionToBeValidated.getAmbientTemp() " +
	 * transactionToBeValidated.getAmbientTemp());
	 * log.debug("thresholdParamtersConfig.getAmbientTempLessThanThreshold() " +
	 * thresholdParamtersConfig.getAmbientTempLessThanThreshold());
	 * 
	 * if (!isThresholdParameterValid(thresholdParamtersConfig.getFf(),
	 * thresholdParamtersConfig.getFfLessThanThreshold(),
	 * transactionToBeValidated.getFf())) { log.debug("In method getFf");
	 * rejectionRemark.append(", Invalid FF: " + transactionToBeValidated.getFf());
	 * transactionToBeValidated.setIsRejected(true); }
	 * 
	 * if (!isThresholdParameterValid(thresholdParamtersConfig.getRshunt(),
	 * thresholdParamtersConfig.getRshuntLessThanThreshold(),
	 * transactionToBeValidated.getRshunt())) { log.debug("In method getRshunt");
	 * rejectionRemark.append(", Invalid Rshunt: " +
	 * transactionToBeValidated.getRshunt());
	 * transactionToBeValidated.setIsRejected(true); }
	 * 
	 * if (!isThresholdParameterValid(thresholdParamtersConfig.getRseries(),
	 * thresholdParamtersConfig.getRseriesLessThanThreshold(),
	 * transactionToBeValidated.getRserie())) { log.debug("In method getRseries");
	 * rejectionRemark.append(", Invalid Rseries: " +
	 * transactionToBeValidated.getRserie());
	 * transactionToBeValidated.setIsRejected(true); }
	 * 
	 * if (!isThresholdParameterValid(thresholdParamtersConfig.getModTemp(),
	 * thresholdParamtersConfig.getModTempLessThanThreshold(),
	 * transactionToBeValidated.getModTemp())) { log.debug("In method getModTemp");
	 * rejectionRemark.append(", Invalid ModTemp: " +
	 * transactionToBeValidated.getModTemp());
	 * transactionToBeValidated.setIsRejected(true); }
	 * 
	 * if (!isThresholdParameterValid(thresholdParamtersConfig.getAmbientTemp(),
	 * thresholdParamtersConfig.getAmbientTempLessThanThreshold(),
	 * transactionToBeValidated.getAmbientTemp())) {
	 * log.debug("In method getAmbientTemp");
	 * rejectionRemark.append(", Invalid AmbientTemp: " +
	 * transactionToBeValidated.getAmbientTemp());
	 * transactionToBeValidated.setIsRejected(true); }
	 * log.info("<<end>>validateTransactionBasedOnOldThresholdValues<<end>>"); }
	 */
}