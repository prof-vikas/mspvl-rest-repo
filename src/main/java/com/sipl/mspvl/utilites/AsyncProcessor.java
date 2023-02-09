package com.sipl.mspvl.utilites;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

import com.opencsv.CSVWriter;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;

import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.entities.TransactionReportMetadata;
import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.TransactionReportMetadataRepository;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.dtos.TransactionReportDto;
import com.sipl.mspvl.enu.ReportStatusEnum;
import com.sipl.mspvl.mappers.ModuleTransactionReportMapper;
import com.sipl.mspvl.mappers.TransactionMapper;

import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableAsync
@Slf4j
public class AsyncProcessor {
	@Autowired
	TransactionMapper transactionMapper;

	@Autowired
	ModuleTransactionReportMapper moduletransictionRepo;

	@Autowired
	TransactionRespository transactionRespository;

	@Autowired
	private TransactionReportMetadataRepository transactionReportMetadataRepository;

	@Async
	public void retrieveTransactionsAndCreateCSVForTransactionBasedOnBarcodeNo(
			List<Transaction> transactionFetchedFromDb, String filePath) {
		try {
			if (!transactionFetchedFromDb.isEmpty()) {
				log.info(
						"<<START>> In retrieveTransactionsAndCreateCSVForTransactionBasedOnBarcodeNo method <<START>>");

				log.debug("Current Thread Name in async method" + Thread.currentThread().getName());

				log.debug("Size of transactionFetchedFromDb From Db is " + transactionFetchedFromDb.size());
				log.info("<<start>> Before mapper <<start>>");

				List<TransactionReportDto> transactionDtos = transactionMapper
						.mapTransactionsToTransactionReportDtos(transactionFetchedFromDb);

				log.info("<<end>> After mapper <<end>>");

				String csvfileName = filePath.concat(".csv");
				String zipfileName = filePath.concat(".zip");

				createCSVFile(csvfileName, transactionDtos);
				log.info("CSV File successfully created");

				// Create zip file

				zipSingleFile(csvfileName, zipfileName);

				log.info("CSV File Zipped successfully");
				// Deleting the file as its not longer needed after zipping
				deleteUnzippedFile(csvfileName);
				deleteFolder(filePath);
				log.info("CSV File Deleted Successfully");
				return;
			}
		} catch (IOException e) {
			log.error("Exception occured in CreateCSVFile ", e);
		} catch (CsvDataTypeMismatchException e) {
			log.error("Exception occured in CreateCSVFile ", e);
		} catch (CsvRequiredFieldEmptyException e) {
			log.error("Exception occured in CreateCSVFile ", e);
		}

	}

//	@Async
//	public void retrieveTransactionsAndCreateCSVForPreElTransactions(User user, String filePath,
//			Integer primaryKeyReportMetadata) {
//		log.info("<<START>> In retrieveTransactionsAndCreateCSVForPreElTransactions method <<START>>");
//
//		log.debug("Current Thread Name in async method" + Thread.currentThread().getName());
//
//		try {
////			java.util.Date startDateUtilDate = new SimpleDateFormat("yyyy-MM-dd").parse(startDate.toString());
////			java.util.Date EndDateUtilDate = new SimpleDateFormat("yyyy-MM-dd").parse(endDate.toString());
//
//			final List<Transaction> preEltransactionFetchedFromDb = (List<Transaction>) transactionRespository
//					.retrievePreElTransactionsBasedOnInputFields(startDate, endDate, lineId, lineSideId, shiftIds);
//			if (null != preEltransactionFetchedFromDb && !(preEltransactionFetchedFromDb.isEmpty())) {
//				log.debug("Size of PreElTransactionFetched From Db is " + preEltransactionFetchedFromDb.size());
//				log.info("<<start>> Before mapper <<start>>");
//
//				List<TransactionReportDto> preElectricDefectModuleTransactionDto = moduletransictionRepo
//						.preELModuleTransactionListToPreELModuleTransactionDtoList(preEltransactionFetchedFromDb);
//				log.info("<<end>> After mapper <<end>>");
//
//				String csvfileName = filePath.concat(".csv");
//				String zipfileName = filePath.concat(".zip");
//
//				createCSVFile(csvfileName, preElectricDefectModuleTransactionDto);
//				log.info("CSV File successfully created");
//
//				// Create zip file
//
//				zipSingleFile(csvfileName, zipfileName);
//
//				log.info("CSV File Zipped successfully");
//				// Deleting the file as its not longer needed after zipping
//				deleteUnzippedFile(csvfileName);
//				log.info("CSV File Deleted Successfully");
//
//				updateTransactionReportMetadataStatus(primaryKeyReportMetadata, ReportStatusEnum.DOWNLOAD, user);
//				log.info("<<END>> In retrieveTransactionsAndCreateCSVForPreElTransactions method <<END>>");
//				return;
//			} else {
//				updateTransactionReportMetadataStatus(primaryKeyReportMetadata, ReportStatusEnum.NO_DATA_FOUND, user);
//				return;
//			}
//		} catch (IOException e) {
//			log.error("Exception occured in CreateCSVFile ", e);
//		} catch (CsvDataTypeMismatchException e) {
//			log.error("Exception occured in CreateCSVFile ", e);
//		} catch (CsvRequiredFieldEmptyException e) {
//			log.error("Exception occured in CreateCSVFile ", e);
//		}
//
//		// update the record with Ready To Download status FAILED
//		updateTransactionReportMetadataStatus(primaryKeyReportMetadata, ReportStatusEnum.FAILED, user);
//		log.info("<<END>> In retrieveTransactionsAndCreateCSVForPreElTransactions method <<END>>");
//
//	}

	private void createCSVFile(String fileName, List<TransactionReportDto> transactionDtos)
			throws IOException, CsvDataTypeMismatchException, CsvRequiredFieldEmptyException {
		CustomBeanToCSVMappingStrategy<TransactionReportDto> mapStrategy = new CustomBeanToCSVMappingStrategy<TransactionReportDto>();
		mapStrategy.setType(TransactionReportDto.class);
		BufferedWriter writer;
		writer = new BufferedWriter(new FileWriter(fileName));
		StatefulBeanToCsv<TransactionReportDto> btcsv = new StatefulBeanToCsvBuilder<TransactionReportDto>(writer)
				.withQuotechar(CSVWriter.NO_QUOTE_CHARACTER).withMappingStrategy(mapStrategy).withSeparator(',')
				.build();
		btcsv.write(transactionDtos);
		writer.close();
	}

	private void zipSingleFile(String fileName, String zipFileName) throws IOException {
		Path source = Paths.get(fileName);

		if (!Files.isRegularFile(source)) {
			log.error("Please provide a file.");
			return;
		}

		try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFileName));
				FileInputStream fis = new FileInputStream(source.toFile());) {

			ZipEntry zipEntry = new ZipEntry(source.getFileName().toString());
			zos.putNextEntry(zipEntry);

			byte[] buffer = new byte[1024];
			int len;
			while ((len = fis.read(buffer)) > 0) {
				zos.write(buffer, 0, len);
			}
			zos.closeEntry();
		}

	}

	private void deleteUnzippedFile(String fileName) {
		File file = new File(fileName);

		if (file.delete()) {
			log.info("File deleted successfully");
		} else {
			log.error("Failed to delete the file");
		}

	}

	private void deleteFolder(String filePath) {
		File file = new File(filePath);

		if (file.delete()) {
			log.info("Folder deleted successfully");
		} else {
			log.error("Folder to delete the file");
		}

	}

	private void updateTransactionReportMetadataStatus(Integer primaryKeyReportMetadata,
			ReportStatusEnum reportStatusEnum, User user) {
		TransactionReportMetadata transactionReportMetadata = transactionReportMetadataRepository
				.findById(primaryKeyReportMetadata).get();
		transactionReportMetadata.setStatus(reportStatusEnum.reportStatusEnumDatatype());
		transactionReportMetadata.setModifiedBy(user.getName());
		transactionReportMetadata.setModifiedTime(LocalDateTime.now());
		transactionReportMetadataRepository.save(transactionReportMetadata);
	}

}
