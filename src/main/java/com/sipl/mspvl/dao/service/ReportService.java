package com.sipl.mspvl.dao.service;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.TimeZone;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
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
	private TransactionMapper transactionMapper;

	@Autowired
	AuditReader auditReader;

	// TODO to complete report table
	public ResponseEntity<TransactionApiResponse> getSpecifiedTransactions(ReportRequest reportRequest) {
		log.info("Dashobaord getSpecifiedTransactions endpoint called");

		int moduleLineId = reportRequest.getModuleLineId();
		SimpleDateFormat pattern = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
		pattern.setTimeZone(TimeZone.getTimeZone("GMT"));
		String fromDate = pattern.format(reportRequest.getFromDate());
		String toDate = pattern.format(reportRequest.getToDate());
		log.info("fromDate: " + fromDate + " toDate: " + toDate);
		List<Transaction> latestTransactionsFilteredByLineId = null;
		if (moduleLineId > 0) {
			latestTransactionsFilteredByLineId = transactionRespository.getTopTransactionsFiltereByDateRange(fromDate,
					toDate, moduleLineId);
		} else {
			latestTransactionsFilteredByLineId = transactionRespository.getAllTransactionsFiltereByDateRange(fromDate,
					toDate);
		}
		log.debug("Transactions fetched from DB: " + latestTransactionsFilteredByLineId);
		List<TransactionDto> transactionDtos = transactionMapper.toTransactionDtos(latestTransactionsFilteredByLineId);
		log.debug("TransactionDtos fetched from DB: " + transactionDtos);
		return new ResponseEntity<>(
				new TransactionApiResponse(null, transactionDtos, HttpStatus.OK, "Transactions found", false),
				HttpStatus.OK);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(ElectricalDefectCode.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<ElectricalDefectCode> audit = q.getResultList();
			if (audit.isEmpty()) {
				return new com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse(null, null, "No Data Available",
						true);
			} else {
				return new com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse(null, HttpStatus.FOUND,
						"Data Found", true);
			}
		} catch (Exception e) {
		}
		return new com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse(null, null,
				"Error Occured Retriving Data", true);
	}
}
