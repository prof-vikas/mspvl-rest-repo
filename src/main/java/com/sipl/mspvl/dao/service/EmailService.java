package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.EmailMaster;
import com.sipl.mspvl.dao.repositories.EmailRepository;
import com.sipl.mspvl.dtos.EmailDto;
import com.sipl.mspvl.mappers.EmailMapper;
import com.sipl.mspvl.response.EmailApiResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailService {

	@Autowired
	AuditReader auditReader;

	@Autowired
	private EmailRepository emailRespository;

	@Autowired
	private EmailMapper emailMapper;

	public EmailApiResponse getAll() {
		try {
			log.info("<<start>> In getAll method <<start>>");
			final List<EmailMaster> emailDetailsFetchFromDb = (List<EmailMaster>) emailRespository
					.findAllActiveEmails();
			log.debug("EmailMaster getAll response: " + emailDetailsFetchFromDb);
			if (null != emailDetailsFetchFromDb) {
				final EmailApiResponse emailApiResponse = new EmailApiResponse(null,
						emailMapper.mapEmailToEmailDtos(emailDetailsFetchFromDb), HttpStatus.FOUND, "Email list found",
						false);
				log.info("Sending getAll response: " + emailApiResponse);
				return emailApiResponse;
			}
			log.info("EmailMaster getAll: no records found");
			return new EmailApiResponse(null, null, HttpStatus.NOT_FOUND, "Email list Not found", true);
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("EmailMaster getAll JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("EmailMaster getAll Exception: ", e);
		}
		return new EmailApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public EmailApiResponse add(EmailDto emailDto) {
		try {
			log.info("<<start>> In add method <<start>>");
			EmailMaster emailIdFetchedFromDb = emailRespository.findByEmailId(emailDto.getEmailId());
			log.debug("EmailMaster Add method response: " + emailIdFetchedFromDb);
			if (emailIdFetchedFromDb != null) {
				if (!emailIdFetchedFromDb.getActive()) {
					emailIdFetchedFromDb.setActive(true);
					final EmailMaster activatedEmail = emailRespository.save(emailIdFetchedFromDb);
					log.info("Activated Email : " + activatedEmail);
					return new EmailApiResponse(emailMapper.mapEmailToEmailDto(activatedEmail), null,
							HttpStatus.CREATED, "EmailId added successfully", false);
				} else
					log.error("EmailId already exists : " + emailDto);
				return new EmailApiResponse(null, null, HttpStatus.ALREADY_REPORTED, "EmailId already exists", true);
			} else {
				EmailMaster emailSavedTodb = emailMapper.mapEmailDtoToEmail(emailDto);
				emailSavedTodb.setActive(true);
				emailSavedTodb.setCreationTime(LocalDateTime.now());
				EmailMaster emailTobeSend = emailRespository.save(emailSavedTodb);
				log.info("EmailId Saved to Db :" + emailTobeSend);
				return new EmailApiResponse(emailMapper.mapEmailToEmailDto(emailTobeSend), null, HttpStatus.CREATED,
						"EmailId added successfully", false);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Database connectivity error,Name: " + emailDto.getName() + ", Error: ", e);
		}
		return new EmailApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public EmailApiResponse deleteById(Integer id) {
		log.info("<<start>> In deleteById method <<start>>");
		try {
			final Optional<EmailMaster> emailIdFetchedFromDb = emailRespository.findById(id);
			log.debug("Email deleteById response: " + emailIdFetchedFromDb);
			if (emailIdFetchedFromDb.isPresent()) {
				EmailMaster emailFromDb = emailIdFetchedFromDb.get();
				emailFromDb.setActive(false);
				emailRespository.save(emailFromDb);
				log.info("Updated Email with id: " + id + ", active set to false");
				final EmailDto emailDtoToSend = emailMapper.mapEmailToEmailDto(emailFromDb);
				log.info("Sending updated emailIdFetchedFromDb response: " + emailDtoToSend);
				return new EmailApiResponse(emailDtoToSend, null, HttpStatus.OK, "EmailId deleted successfully", false);
			} else {
				return new EmailApiResponse(null, null, HttpStatus.NOT_FOUND, "EmailId doesn't exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Email deleteById JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("Email deleteById Exception: ", e);
		}
		return new EmailApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public EmailApiResponse update(EmailDto emailDto) {
		log.info("<<start>> In update method <<start>>");
		try {
			Optional<EmailMaster> emailFromDb = emailRespository.findById(emailDto.getId());
			if (emailFromDb.isPresent()) {
				EmailMaster emailSavedTodb = emailMapper.mapEmailDtoToEmail(emailDto);
				emailSavedTodb.setModifiedTime(LocalDateTime.now());
				EmailMaster updatedEmail = emailRespository.save(emailSavedTodb);
				return new EmailApiResponse(emailMapper.mapEmailToEmailDto(updatedEmail), null, HttpStatus.OK,
						"Email Updated Successfully", false);
			} else {
				log.error("EmailId Does Not Exists : ", emailDto.getEmailId());
				return new EmailApiResponse(null, null, HttpStatus.NOT_FOUND, "EmailId Does Not Exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Database connectivity error,Name: " + emailDto.getName() + ", Error: ", e);
			return new EmailApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
		}
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(EmailMaster.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<EmailMaster> audit = q.getResultList();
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
