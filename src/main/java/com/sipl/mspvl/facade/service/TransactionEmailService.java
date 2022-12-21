package com.sipl.mspvl.facade.service;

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
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.mail.MessagingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import com.opencsv.CSVWriter;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;
import com.sipl.mspvl.dao.entities.EmailMaster;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.repositories.EmailRepository;
import com.sipl.mspvl.dao.repositories.TransactionRespository;
import com.sipl.mspvl.dtos.TransactionReportDto;
import com.sipl.mspvl.mappers.TransactionMapper;
import com.sipl.mspvl.request.EmailDetailsRequest;
import com.sipl.mspvl.utilites.CustomBeanToCSVMappingStrategy;
import com.sipl.mspvl.utilites.SendEmailToClient;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@EnableAsync
public class TransactionEmailService {

	@Autowired
	private TransactionRespository transactionRespository;

	@Autowired
	private TransactionMapper transactionMapper;

	@Autowired
	private EmailRepository emailRepository;

	@Value("${transaction.report.csv.zip.path}")
	private String baseFolder;

	@Value("${email.subject}")
	private String emailSubject;

	@Value("${spring.mail.username}")
	private String fromEmail;

	@Value("${email.body}")
	private String emailBody;

	@Autowired
	private SendEmailToClient sendEmailToClient;

	@Async
	public void sendUpdatedGradeTransactionOnEmailInCSVformat(String moduleSerialNumber) {
		List<Transaction> getGradeUpdateTransactions = transactionRespository
				.findAllGradeUpdateTransactionBasedOnBarcodeNo(moduleSerialNumber);
		if (getGradeUpdateTransactions.size() > 0 && getGradeUpdateTransactions != null) {
			log.info("Grade Update Transaction Fetched From DB----------> " + getGradeUpdateTransactions.size());
			List<TransactionReportDto> transactionDetailsToBeConvertedToCsv = transactionMapper
					.mapTransactionsToTransactionReportDtos(getGradeUpdateTransactions);
			log.info("Transaction Mapped ----------> " + transactionDetailsToBeConvertedToCsv);
			String pathOfZipFile = createFolderFileStructureForCsv(transactionDetailsToBeConvertedToCsv,
					moduleSerialNumber);
			if (pathOfZipFile != null) {
				List<String> uniqueEmailIds = getUniqueEmailsFromDb();
				sendCsvFileAsAnAttachementOnEmail(uniqueEmailIds, pathOfZipFile);
			}
		} else {
			log.error("No Transaction Details Found");
		}
	}

	private List<String> getUniqueEmailsFromDb() {
		log.info("<<start>> getUniqueEmailsFromDb  <<start>>");
		List<EmailMaster> emailDetailsFetchedFromDb = emailRepository.findAllActiveEmails();
		List<String> uniqueEmails = emailDetailsFetchedFromDb.stream().map(uniqueEmail -> uniqueEmail.getEmailId())
				.distinct().collect(Collectors.toList());
		log.info("Unique Emails Fetched From Db " + uniqueEmails);
		log.info("<<end>> getUniqueEmailsFromDb  <<end>>");
		return uniqueEmails;
	}

	private String createFolderFileStructureForCsv(List<TransactionReportDto> transactionReports,
			String moduleSerialNumber) {
		log.info("<<start>> createFolderFileStructureForCsv  <<start>>");
		String zipfileName = null;
		LocalDate date = LocalDate.now();
		String folderName = baseFolder.concat(moduleSerialNumber + "/" + date).replaceAll(" ", "_").replaceAll("-",
				"_");
		log.info("Folder Path  " + folderName);
		File pathToStoreCsvFile = new File(folderName);
		if (!pathToStoreCsvFile.exists()) {
			pathToStoreCsvFile.mkdirs();
		}
		log.info("File Path  " + pathToStoreCsvFile.getAbsolutePath());
//			log.info("Path To Save Csv File is " + fullyQualifiedFilePath);
		String csvfileName = pathToStoreCsvFile.getAbsolutePath().concat(".csv");
		zipfileName = pathToStoreCsvFile.getAbsolutePath().concat(".zip");
		try {
			createCSVFile(csvfileName, transactionReports);
		} catch (CsvDataTypeMismatchException | CsvRequiredFieldEmptyException | IOException e1) {
			log.error("Exception While Creating the CSV File ", e1);
		}
		log.info("CSV File successfully created");
		// Create zip file
		try {
			zipSingleFile(csvfileName, zipfileName);
		} catch (IOException e1) {
			log.error("Exception While Zipping the CSV File ", e1);
		}
		deleteUnzippedFile(csvfileName);
		return zipfileName;
	}

	private void createCSVFile(String fileName, List<TransactionReportDto> transactionReportDto)
			throws IOException, CsvDataTypeMismatchException, CsvRequiredFieldEmptyException {
		log.info("<<start>> createCSVFile  <<start>>");
		CustomBeanToCSVMappingStrategy<TransactionReportDto> mapStrategy = new CustomBeanToCSVMappingStrategy<TransactionReportDto>();
		mapStrategy.setType(TransactionReportDto.class);
		BufferedWriter writer;

		writer = new BufferedWriter(new FileWriter(fileName));
		StatefulBeanToCsv<TransactionReportDto> btcsv = new StatefulBeanToCsvBuilder<TransactionReportDto>(writer)
				.withQuotechar(CSVWriter.NO_QUOTE_CHARACTER).withMappingStrategy(mapStrategy).withSeparator(',')
				.build();
		btcsv.write(transactionReportDto);
		writer.close();
		log.info("<<end>> createCSVFile  <<end>>");
	}

	private void zipSingleFile(String fileName, String zipFileName) throws IOException {
		log.info("<<start>> zipSingleFile <<start>>");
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
		log.info("<<end>> zipSingleFile <<end>>");
	}

	private void deleteUnzippedFile(String fileName) {
		log.info("<<start>> deleteUnzippedFile <<start>>");
		File file = new File(fileName);
		if (file.delete()) {
			log.info("File deleted successfully");
		} else {
			log.error("Failed to delete the file");
		}
		log.info("<<end>> deleteUnzippedFile <<end>>");
	}

	private void sendCsvFileAsAnAttachementOnEmail(List<String> emails, String filePath) {
		log.info("<<start>> sendCsvFileAsAnAttachementOnEmail <<start>>");
		LocalDate todayDate = LocalDate.now();
		for (String email : emails) {
			EmailDetailsRequest emailDetailsRequest = new EmailDetailsRequest();
			emailDetailsRequest.setFromEmail(fromEmail);
			emailDetailsRequest.setToEmail(email);
			String subject = emailSubject + " " + todayDate;
			emailDetailsRequest.setSubject(subject);
			emailDetailsRequest.setBody(emailBody);
			try {
				sendEmailToClient.fetchCsvFileFromDirectorySendItAsAttachementOnEmail(emailDetailsRequest, filePath);
				log.info("Email Send Successfully to Client " + email);
			} catch (MessagingException e) {
				log.error("Exception is ", e);
			}
		}
		log.info("<<end>> sendCsvFileAsAnAttachementOnEmail <<end>>");
	}
}
