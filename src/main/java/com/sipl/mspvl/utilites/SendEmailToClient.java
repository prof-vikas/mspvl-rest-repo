package com.sipl.mspvl.utilites;

import java.io.File;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.request.EmailDetailsRequest;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SendEmailToClient {

	@Autowired
	private JavaMailSender mailSender;

	public void fetchCsvFileFromDirectorySendItAsAttachementOnEmail(EmailDetailsRequest emailDetailsRequest,
			String zipFileName) throws MessagingException {
		log.info("<<start>> fetchCsvFileFromDirectorySendItAsAttachement <<start>>");
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);
		mimeMessageHelper.setFrom(emailDetailsRequest.getFromEmail());
		mimeMessageHelper.setTo(emailDetailsRequest.getToEmail());
		mimeMessageHelper.setText(emailDetailsRequest.getBody());
		mimeMessageHelper.setSubject(emailDetailsRequest.getSubject());
		FileSystemResource fileSystem = new FileSystemResource(new File(zipFileName));
		mimeMessageHelper.addAttachment(fileSystem.getFilename(), fileSystem);
		log.info("Mail Send...");
		log.info("<<end>> fetchCsvFileFromDirectorySendItAsAttachement <<end>>");
		mailSender.send(mimeMessage);
	}
}
