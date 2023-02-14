package com.sipl.mspvl.facade.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dao.entities.Grade;
import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.entities.VisualDefectCode;
import com.sipl.mspvl.dao.repositories.ElectricalDefectCodeRespository;
import com.sipl.mspvl.dao.repositories.GradeRespository;
import com.sipl.mspvl.dao.repositories.SunSimulatorRespository;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.dao.repositories.VisualDefectCodeRespository;
import com.sipl.mspvl.dao.service.sp.StoredProcedureService;
import com.sipl.mspvl.dao.service.sp.model.DashboardTransaction;
import com.sipl.mspvl.dtos.SunSimulatorSummaryDto;
import com.sipl.mspvl.dtos.TransactionDto;
import com.sipl.mspvl.mappers.TransactionMapper;
import com.sipl.mspvl.response.SunSimulatorSummaryApiResponse;
import com.sipl.mspvl.response.TransactionApiResponse;
import com.sipl.mspvl.response.TransactionSummaryApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DashboardService {
	@Autowired
	private TransactionRespository transactionRespository;

	@Autowired
	private StoredProcedureService storedProcedureService;

	@Autowired
	private TransactionMapper transactionMapper;

	@Autowired
	private GradeRespository gradeRespository;

	@Autowired
	private SunSimulatorRespository sunSimulatorRespository;

	@Autowired
	private VisualDefectCodeRespository visualDefectCodeRespository;

	@Autowired
	private ElectricalDefectCodeRespository electricalDefectCodeRespository;

	public ResponseEntity<TransactionApiResponse> getLatestTransactions(int count) {
		log.info("Dashobaord get transactions endpoint called");
		try {
			final List<DashboardTransaction> latestTransactionFromDbAsPerCount = storedProcedureService
					.getLatestTransactionFromDbAsPerCount(count);

			if (latestTransactionFromDbAsPerCount != null) {
				final List<TransactionDto> latestTransactionDtos = latestTransactionFromDbAsPerCount.stream().distinct()
						.map(dashboardTransaction -> updateTransaction(dashboardTransaction))
						.collect(Collectors.toList());
				return new ResponseEntity<>(new TransactionApiResponse(null, latestTransactionDtos, HttpStatus.OK,
						"Transaction list found", false), HttpStatus.OK);
			}
		} catch (final Exception e) {
			log.error("Exception while fetching transactions: ", e);
		}
		return new ResponseEntity<>(
				new TransactionApiResponse(null, null, HttpStatus.NOT_FOUND, "Transactions not found", true),
				HttpStatus.OK);
	}

	public ResponseEntity<SunSimulatorSummaryApiResponse> getSunSimulatorStatus(int hours) {
		log.info("Dashobaord get transaction summary endpoint called");

		try {
			final TreeMap<String, Integer> transactionSummaryMap = new TreeMap<>(
					storedProcedureService.getTransactionSummary(hours));
			if (transactionSummaryMap != null) {
				final TreeMap<String, SunSimulatorSummaryDto> sunSimulatorSummaryMap = new TreeMap<>();
				final List<SunSimulator> sunSimulators = (List<SunSimulator>) sunSimulatorRespository.findAll();
				if (sunSimulators != null && !sunSimulators.isEmpty()) {
					sunSimulators.stream().forEach(sunSimulator -> {
						if (transactionSummaryMap.containsKey(sunSimulator.getName())) {
							sunSimulatorSummaryMap.put(sunSimulator.getName(),
									new SunSimulatorSummaryDto(transactionSummaryMap.get(sunSimulator.getName()),
											sunSimulator.isSunSimulatorOnline()));
						}
					});
				}

				return new ResponseEntity<>(new SunSimulatorSummaryApiResponse(sunSimulatorSummaryMap, HttpStatus.OK,
						"details found ", false), HttpStatus.OK);

			}
		} catch (final Exception e) {
			log.error("Exception while fetching transaction summary: ", e);
		}

		return new ResponseEntity<>(
				new SunSimulatorSummaryApiResponse(null, HttpStatus.NOT_FOUND, "Transactions not found", true),
				HttpStatus.OK);
	}

	public ResponseEntity<TransactionSummaryApiResponse> getTransactionSummary(int hours) {
		log.info("Dashobaord get transaction summary endpoint called");

		try {
			// transactionSummaryMap = getMockTransactionSummary();
			final Map<String, Integer> transactionSummaryMap = storedProcedureService.getTransactionSummary(hours);
			if (transactionSummaryMap != null) {
				return new ResponseEntity<>(new TransactionSummaryApiResponse(transactionSummaryMap, HttpStatus.OK,
						"Transactions found", false), HttpStatus.OK);
			}
		} catch (final Exception e) {
			log.error("Exception while fetching transaction summary: ", e);
		}
		return new ResponseEntity<>(
				new TransactionSummaryApiResponse(null, HttpStatus.NOT_FOUND, "Transactions not found", true),
				HttpStatus.OK);
	}

	private TransactionDto updateTransaction(DashboardTransaction dashboardTransaction) {
		final TransactionDto dashboardTransactionMappedToTransactionDto = transactionMapper
				.mapDashboardTransactionToTransactionDto(dashboardTransaction);
		final Optional<Grade> gradeById = gradeRespository.findById(dashboardTransaction.getGradeId());
		final Optional<SunSimulator> sunSimulatorById = sunSimulatorRespository
				.findById(dashboardTransaction.getSunSimulatorId());
		final Optional<VisualDefectCode> visualDefectById = visualDefectCodeRespository
				.findById(dashboardTransaction.getVisualDefectCodeId());
		final Optional<ElectricalDefectCode> electricalDefectById = electricalDefectCodeRespository
				.findById(dashboardTransaction.getElectricalDefectCodeId());

		if (gradeById.isPresent())
			dashboardTransactionMappedToTransactionDto.setGrade(gradeById.get().getName());

		if (sunSimulatorById.isPresent())
			dashboardTransactionMappedToTransactionDto.setSunSimulatorName(sunSimulatorById.get().getName());

		if (visualDefectById.isPresent())
			dashboardTransactionMappedToTransactionDto.setVisualDefect(visualDefectById.get().getCode());

		if (electricalDefectById.isPresent())
			dashboardTransactionMappedToTransactionDto.setElectricalDefect(electricalDefectById.get().getCode());

		return dashboardTransactionMappedToTransactionDto;
	}
}