package com.sipl.mspvl.dao.service;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.TimeZone;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.dao.repositories.TransactionSpecification;
import com.sipl.mspvl.dtos.TransactionDto;
import com.sipl.mspvl.mappers.TransactionMapper;
import com.sipl.mspvl.request.ReportRequest;
import com.sipl.mspvl.response.TransactionApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ReportService {

	@Autowired
	private TransactionRespository transactionRespository;

	@Autowired
	private TransactionSpecification transactionSpecification;

	@Autowired
	private TransactionMapper transactionMapper;

	public ResponseEntity<TransactionApiResponse> getSpecifiedTransactions(ReportRequest reportRequest) {
		log.info("Dashobaord getSpecifiedTransactions endpoint called");

		int moduleLineId = reportRequest.getModuleLineId();
		Integer modeOftransection = reportRequest.getModeOftransection();

		SimpleDateFormat pattern = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
		pattern.setTimeZone(TimeZone.getTimeZone("GMT"));

		String fromDateStr = pattern.format(reportRequest.getFromDate());
		String toDateStr = pattern.format(reportRequest.getToDate());

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

		LocalDateTime fromDate = ZonedDateTime.parse(fromDateStr, formatter.withZone(ZoneId.of("GMT")))
				.toLocalDateTime();
		LocalDateTime toDate = ZonedDateTime.parse(toDateStr, formatter.withZone(ZoneId.of("GMT"))).toLocalDateTime();

		log.info("fromDate: " + fromDate + " toDate: " + toDate);
		List<Transaction> latestTransactionsFilteredByLineId = transactionSpecification
				.filterByDateRangeAndModuleLine(fromDate, toDate, moduleLineId, modeOftransection);

		log.debug("Transactions fetched from DB: " + latestTransactionsFilteredByLineId);
		List<TransactionDto> transactionDtos = transactionMapper.toTransactionDtos(latestTransactionsFilteredByLineId);
		log.debug("TransactionDtos fetched from DB: " + transactionDtos);
		return new ResponseEntity<>(
				new TransactionApiResponse(null, transactionDtos, HttpStatus.OK, "Transactions found", false),
				HttpStatus.OK);
	}
}
