package com.sipl.mspvl.dao.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.entities.TransactionReportMetadata;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.TransactionReportMetadataRepository;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.dao.repositories.UserRespository;
import com.sipl.mspvl.dtos.TransactionReportMetadataDto;
import com.sipl.mspvl.mappers.TransactionMapper;
import com.sipl.mspvl.mappers.TransactionReportMetadataMapper;
import com.sipl.mspvl.response.TransactionsApiResponse;
import com.sipl.mspvl.utilites.AsyncProcessor;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TransactionReportServiceImpl implements TransactionReportService {

	@Autowired
	private TransactionReportMetadataRepository transactionReportMetadataRepository;

	@Autowired
	private AsyncProcessor asyncProcessor;

	@Autowired
	private UserRespository userRepository;

	@Autowired
	private TransactionRespository transactionRespository;

	@Autowired
	private TransactionMapper transactionMapper;

	@Value("${transaction.report.csv.zip.path}")
	private String baseFolder;

	@Override
	public ResponseEntity<Resource> retrieveTransactionsInFile(String filePath) {
		log.info("<<start>> In retrieveTransactionsInFile method <<start>>");
		InputStreamResource resource = null;
		HttpHeaders headers = new HttpHeaders();
//		String fullFilePath = baseFolder.concat(filePath);
		
		File fileToDownload = new File(filePath);
		try {
			log.debug("File Name Is " + filePath);
			log.debug("Folder Name Is " + fileToDownload.getAbsolutePath());
			resource = new InputStreamResource(new FileInputStream(fileToDownload));
			headers.add("Content-Disposition", "attachment; filename=" + fileToDownload.getName());
			headers.add("Content-Type", "application/zip");

			log.info("<<end>> retrieveTransactionsInFile <<end>>");
			return ResponseEntity.ok().headers(headers).contentLength(fileToDownload.length())
					.contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
		
		} catch (FileNotFoundException e) {
			log.error("Error occured", e);
		}
		return ResponseEntity.noContent().build();
	}

	/*
	 * @Override public TransactionReportApiResponse
	 * retrieveReportTransactions(String userId) {
	 * log.info("<<start>> In retrievePreElTransactions method <<start>>");
	 * List<Integer> filterStatus = new ArrayList<Integer>();
	 * filterStatus.add(ReportStatusEnum.ARCHIVE.reportStatusEnumDatatype()); //
	 * filterStatus.add(ReportStatusEnum.NO_DATA_FOUND.reportStatusEnumDatatype());
	 * return new TransactionReportApiResponse( transactionReportMetadataMapper.
	 * preTransactionReportMetadataListToTransactionReportMetadataDtoList(
	 * transactionReportMetadataRepository.findByUserId(userId, filterStatus,
	 * PageRequest.of(0, 10))), null, HttpStatus.OK, "Request Processed", false); }
	 */

	/*
	 * @Override public TransactionReportApiResponse
	 * receiveRequestToRetrievePreElTransactions(Integer userId, LocalDate
	 * startDate, LocalDate endDate, List<Integer> lineId, List<Integer> lineSideId,
	 * List<Integer> shiftIds) {
	 * log.info("<<start>> In retrievePreElTransactions method <<start>>");
	 * log.debug("Current Thread Name " + Thread.currentThread().getName());
	 * 
	 * String fullyQualifiedFilePath = createFolderFileStructureForCsv(userId);
	 * 
	 * User user = userRepository.findByUserId(userId);
	 * 
	 * // Write the record in transaction_report_metadata table with status
	 * InProgress TransactionReportMetadata transactionReportMetadata =
	 * createAndSaveReportMetadata(user, startDate, endDate, lineId, lineSideId,
	 * shiftIds, fullyQualifiedFilePath); TransactionReportMetadataDto dto =
	 * transactionReportMetadataMapper
	 * .mapTransactionReportMetadataToTransactionReportMetadataDto(
	 * transactionReportMetadata); fullyQualifiedFilePath =
	 * baseFolder.concat(fullyQualifiedFilePath);
	 * log.debug("fullyQualifiedFilePath for Async call " + fullyQualifiedFilePath);
	 * asyncProcessor.retrieveTransactionsAndCreateCSVForPreElTransactions(user,
	 * startDate, endDate, lineId, lineSideId, shiftIds, fullyQualifiedFilePath,
	 * transactionReportMetadata.getId()); return new
	 * TransactionReportApiResponse(null, dto, HttpStatus.OK, "Request received",
	 * false); }
	 */
	private String createFolderFileStructureForCsv(String userId) {
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HHmmss");
		LocalDateTime now = LocalDateTime.now();

		String folderName = baseFolder.concat(userId + "\\");

		boolean isExist = new File(folderName).exists();
		if (!isExist) {
			new File(folderName).mkdir();
		}
		String fullyQualifiedFilePath = folderName.concat(dtf.format(now));
		fullyQualifiedFilePath = fullyQualifiedFilePath.replaceAll(" ", "_").replaceAll("-", "_");
		log.info("File Path  " + fullyQualifiedFilePath);
		fullyQualifiedFilePath = fullyQualifiedFilePath.substring(baseFolder.length());
		log.info("File Path  " + fullyQualifiedFilePath);

		return fullyQualifiedFilePath;
	}

	private TransactionReportMetadata createAndSaveReportMetadata(User user, String barcode,
			String fullyQualifiedFilePath) {
		TransactionReportMetadata transactionReportMetadata = new TransactionReportMetadata();
		transactionReportMetadata.setCreatedTime(LocalDateTime.now());
		transactionReportMetadata.setFilePath(fullyQualifiedFilePath.concat(".zip"));
		transactionReportMetadata.setBarcode(barcode);
		transactionReportMetadata.setUserId(user.getUserId());
		transactionReportMetadata = transactionReportMetadataRepository.save(transactionReportMetadata);
		return transactionReportMetadata;
	}

	@Override
	public TransactionsApiResponse receiveRequestToRetrievePreElTransactions(String userId, String barcode,
			Optional<Integer> pageNum, Optional<Integer> pageSize) {
		log.info("<<start>> In retrievePreElTransactions method <<start>>");
		log.debug("Current Thread Name " + Thread.currentThread().getName());
		String[] barcodeToFetch = barcode.split(",");
		log.info("barcodeToFetch " + barcodeToFetch[1]);
		List<Transaction> transactionToBeMapped = new ArrayList<Transaction>();
		for (String barcodes : barcodeToFetch) {
			List<Transaction> transactionFetchedFromDb = transactionRespository
					.findAllPreviousTransactionBasedOnInputField(barcodes);
			if (transactionFetchedFromDb != null && !transactionFetchedFromDb.isEmpty()) {
				transactionToBeMapped.addAll(transactionFetchedFromDb);
			}
		}
		String fullyQualifiedFilePath = createFolderFileStructureForCsv(userId);

		User user = userRepository.findByUserId(userId);

		// Write the record in transaction_report_metadata table with status InProgress
		TransactionReportMetadata transactionReportMetadata = createAndSaveReportMetadata(user, barcode,
				fullyQualifiedFilePath);
//		TransactionReportMetadataDto dto = transactionReportMetadataMapper
//				.mapTransactionReportMetadataToTransactionReportMetadataDto(transactionReportMetadata);
		fullyQualifiedFilePath = baseFolder.concat(fullyQualifiedFilePath);
		String zipFolderPath = fullyQualifiedFilePath + ".zip";
		log.debug("fullyQualifiedFilePath for Async call " + fullyQualifiedFilePath);
		asyncProcessor.retrieveTransactionsAndCreateCSVForTransactionBasedOnBarcodeNo(transactionToBeMapped,
				fullyQualifiedFilePath);
		if (!transactionToBeMapped.isEmpty()) {
			Page<Transaction> transactionToMap = convertListToPage(transactionToBeMapped, pageNum, pageSize);
		
		Page<TransactionReportMetadataDto> transactionsToBeSendToUI = transactionMapper
				.mapTransactionToTransactionReportMetaDataDtos(transactionToMap);
		return new TransactionsApiResponse(transactionsToBeSendToUI, null, zipFolderPath, HttpStatus.FOUND,
				"Module Transaction Details Found", false);
		}
		return new TransactionsApiResponse(null, null, zipFolderPath, HttpStatus.NOT_FOUND,
				"Module Transaction Details Not Found", true);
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

}
