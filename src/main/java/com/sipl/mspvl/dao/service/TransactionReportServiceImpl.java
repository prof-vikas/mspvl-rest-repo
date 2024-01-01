package com.sipl.mspvl.dao.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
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

	@Value("${folder.path}")
	private String baseFolder;

	@Autowired
	AuditReader auditReader;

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

	private String createFolderFileStructureForCsv(String userId) {
		log.info("<<start>> In createFolderFileStructureForCsv method <<start>>");
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HHmmss");
		LocalDateTime now = LocalDateTime.now();

		String folderName = baseFolder.concat(userId + "\\");
		log.info("folderName-----> " + folderName);
		boolean isExist = new File(folderName).exists();
		if (!isExist) {
			log.info("Path to create Folder For First Time " + folderName);
			File file = new File(folderName);
			file.mkdirs();
		}
		String fullyQualifiedFilePath = folderName.concat(dtf.format(now));
		String updatedFilePath = fullyQualifiedFilePath.replaceAll(" ", "_").replaceAll("-", "_");
		log.info("File Path  " + updatedFilePath);
		String pathToSaveCSVFile = updatedFilePath.substring(baseFolder.length());
		log.info("Path To Save CSV " + pathToSaveCSVFile);
		log.info("<<end>>  createFolderFileStructureForCsv  <<end>>");
		return pathToSaveCSVFile;
	}

	private TransactionReportMetadata createAndSaveReportMetadata(User user, String barcode,
			String fullyQualifiedFilePath) {
		log.info("<<start>> In createAndSaveReportMetadata method <<start>>");
		TransactionReportMetadata transactionReportMetadata = new TransactionReportMetadata();
		transactionReportMetadata.setCreatedTime(LocalDateTime.now());
		transactionReportMetadata.setFilePath(fullyQualifiedFilePath.concat(".zip"));
		transactionReportMetadata.setBarcode(barcode);
		transactionReportMetadata.setUserId(user.getUserId());
		transactionReportMetadata = transactionReportMetadataRepository.save(transactionReportMetadata);
		log.info("<<end>> In createAndSaveReportMetadata method <<end>>");
		return transactionReportMetadata;
	}

	public TransactionsApiResponse receiveRequestToRetrievePreElTransactions(String userId, String barcode,
			Optional<Integer> pageNum, Optional<Integer> pageSize) {
		log.info("<<start>> In retrievePreElTransactions method <<start>>");
		log.debug("Current Thread Name " + Thread.currentThread().getName());
		try {
			String[] barcodeToFetch = barcode.split(",");
			List<Transaction> transactionFetchedFromDb = null;
			List<Transaction> transactionToBeMapped = new ArrayList<Transaction>();
			if (barcode.contains(",")) {
				for (String barcodes : barcodeToFetch) {
					transactionFetchedFromDb = transactionRespository
							.findAllPreviousTransactionBasedOnInputField(barcodes);
					if (transactionFetchedFromDb != null && !transactionFetchedFromDb.isEmpty()) {
						transactionToBeMapped.addAll(transactionFetchedFromDb);
					}
				}
			} else {
				transactionFetchedFromDb = transactionRespository.findAllPreviousTransactionBasedOnInputField(barcode);
				if (transactionFetchedFromDb != null && !transactionFetchedFromDb.isEmpty()) {
					transactionToBeMapped.addAll(transactionFetchedFromDb);
				} else {
					return new TransactionsApiResponse(null, null, null, HttpStatus.NOT_FOUND,
							"Module Transaction Details Not Found", true);
				}
			}
			String fullyQualifiedFilePath = createFolderFileStructureForCsv(userId);
			User user = userRepository.findByUserId(userId);
			// Write the record in transaction_report_metadata table with status InProgress
			TransactionReportMetadata transactionReportMetadata = createAndSaveReportMetadata(user, barcode,
					fullyQualifiedFilePath);
			fullyQualifiedFilePath = baseFolder.concat(fullyQualifiedFilePath);
			String zipFolderPath = fullyQualifiedFilePath + ".zip";
			log.info("fullyQualifiedFilePath for Async call " + zipFolderPath);
			if (!transactionToBeMapped.isEmpty() && transactionToBeMapped != null) {
				asyncProcessor.retrieveTransactionsAndCreateCSVForTransactionBasedOnBarcodeNo(transactionToBeMapped,
						fullyQualifiedFilePath);
				Page<Transaction> transactionToMap = convertListToPage(transactionToBeMapped, pageNum, pageSize);
				Page<TransactionReportMetadataDto> transactionsToBeSendToUI = transactionMapper
						.mapTransactionToTransactionReportMetaDataDtos(transactionToMap);
				return new TransactionsApiResponse(transactionsToBeSendToUI, null, zipFolderPath, HttpStatus.FOUND,
						"Module Transaction Details Found", false);
			}
			return new TransactionsApiResponse(null, null, zipFolderPath, HttpStatus.NOT_FOUND,
					"Module Transaction Details Not Found", true);
		} catch (Exception e) {
			log.error(" Exception In getAllPerviousTransactionBasedOnBarcodeNo ", e);
		}
		return new TransactionsApiResponse(null, null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
				true);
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

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(TransactionReportMetadata.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<TransactionReportMetadata> audit = q.getResultList();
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
