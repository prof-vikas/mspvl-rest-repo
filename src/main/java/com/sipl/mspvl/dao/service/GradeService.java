package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.Grade;
import com.sipl.mspvl.dao.repositories.GradeRespository;
import com.sipl.mspvl.dtos.GradeDto;
import com.sipl.mspvl.mappers.GradeMapper;
import com.sipl.mspvl.response.GradeApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@CacheConfig(cacheNames = "grades")
public class GradeService {
	@Autowired
	private GradeRespository gradeRespository;

	@Autowired
	private GradeMapper gradeMapper;

	@Autowired
	AuditReader auditReader;

	@CacheEvict(allEntries = true)
	public GradeApiResponse add(GradeDto gradeDtoToBeAdded) {
		try {
			log.info("In Grade add endpoint: " + gradeDtoToBeAdded);
			final Grade gradeFetchedFromDb = gradeRespository.findGradeByName(gradeDtoToBeAdded.getName());
			log.info("Grade from Database is " + gradeFetchedFromDb);
			if (gradeFetchedFromDb != null) {
				if (!gradeFetchedFromDb.getActive()) {
					gradeFetchedFromDb.setActive(true);
					gradeFetchedFromDb.setDescription(gradeDtoToBeAdded.getDescription());
					final Grade activatedGrade = gradeRespository.save(gradeFetchedFromDb);
					log.info("Activated Grade : " + activatedGrade);
					return new GradeApiResponse(gradeMapper.mapGradeToGradeDto(activatedGrade), null,
							HttpStatus.CREATED, "grade added", false);
				} else
					log.error("Grade already exists : " + gradeDtoToBeAdded);
				return new GradeApiResponse(null, null, HttpStatus.ALREADY_REPORTED, "Grade already exists", true);

			} else {
				Grade gradeSavedTodb = gradeMapper.mapGradeDtosToGrade(gradeDtoToBeAdded);
				gradeSavedTodb.setActive(true);
				gradeSavedTodb.setCreationTime(LocalDateTime.now());
				Grade gradeTobeSend = gradeRespository.save(gradeSavedTodb);
				log.info("Grade Saved" + gradeTobeSend);
				return new GradeApiResponse(gradeMapper.mapGradeToGradeDto(gradeTobeSend), null, HttpStatus.CREATED,
						"grade added successfully", false);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Database connectivity error,Name: " + gradeDtoToBeAdded.getName() + ", Error: ", e);
		}
		return new GradeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@Cacheable
	public GradeApiResponse getAll() {
		log.info("Grade getAll endpoint");
		try {
			final List<Grade> gradeList = (List<Grade>) gradeRespository.findAll();
			log.debug("Grade getAll response from DB: " + gradeList);
			if (!gradeList.isEmpty()) {
				final GradeApiResponse gradeApiResponse = new GradeApiResponse(null,
						gradeMapper.mapGradesToGradeDtos(gradeList), HttpStatus.OK, "Grade list found", false);
				log.debug("Sending Grade getAll response: " + gradeApiResponse);
				return gradeApiResponse;
			} else {
				log.info("Sending Grade getAll response: no records found");
				return new GradeApiResponse(null, null, HttpStatus.NOT_FOUND, "Grade list Not found", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Grade getAll JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("Grade getAll Exception: ", e);
		}
		return new GradeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@Cacheable
	public GradeApiResponse getById(Integer gradeId) {
		log.info("In getById method ID: " + gradeId);
		try {
			final Optional<Grade> gradeByID = gradeRespository.findById(gradeId);
			log.debug("Grade getById response from DB: " + gradeByID);
			if (gradeByID.isPresent()) {
				final GradeDto receivedGradeDto = gradeMapper.mapGradeToGradeDto(gradeByID.get());
				return new GradeApiResponse(receivedGradeDto, null, HttpStatus.OK, "GradeId fetched" + gradeId, false);
			} else {
				log.info("Sending Grade getById response: no records found");
				return new GradeApiResponse(null, null, HttpStatus.NOT_FOUND, "GradeId doesn't exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Grade getAll JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("Grade getAll Exception: ", e);
		}
		return new GradeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@CacheEvict(allEntries = true)
	public GradeApiResponse deleteById(Integer gradeId) {
		log.info("In Grade deleteById method ID: " + gradeId);
		try {
			final Optional<Grade> gradeIdFetchedFromDb = gradeRespository.findById(gradeId);
			log.debug("Grade deleteById response: " + gradeIdFetchedFromDb);
			if (gradeIdFetchedFromDb.isPresent()) {
				Grade gradeFromDb = gradeIdFetchedFromDb.get();
				gradeFromDb.setActive(false);
				gradeRespository.save(gradeFromDb);
				log.info("Updated Grade with id: " + gradeId + ", active set to false");
				final GradeDto gradeDtoToSend = gradeMapper.mapGradeToGradeDto(gradeFromDb);
				log.debug("Sending updated gradeIdFetchedFromDb response: " + gradeDtoToSend);
				return new GradeApiResponse(gradeDtoToSend, null, HttpStatus.OK, "Grade  Deleted Successfully ", false);
			} else {
				return new GradeApiResponse(null, null, HttpStatus.NOT_FOUND, "Grade Id Doesn't Exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Grade getAll JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("Grade getAll Exception: ", e);
		}
		return new GradeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}
//    @CacheEvict(allEntries = true)
//    public GradeApiResponse update(GradeDto gradeDto) {
//        try {
//            final Optional<Grade> optionalGradeCodeFetchedFromDb = gradeRespository.updateGrade(gradeDto.getId());
//            if (optionalGradeCodeFetchedFromDb.isPresent()) {
//                Grade gradeCodeFetchedFromDb = optionalGradeCodeFetchedFromDb.get();
//                gradeCodeFetchedFromDb.setName(gradeDto.getName());
//                gradeCodeFetchedFromDb.setDescription(gradeDto.getDescription());
//
//                final Grade gradeUpdatedToDb = gradeRespository.save(gradeCodeFetchedFromDb);
//                log.info("Grade details updated " + gradeCodeFetchedFromDb);
//                return new GradeApiResponse(gradeMapper.mapGradeToGradeDto(gradeUpdatedToDb), null, HttpStatus.OK,
//                        "Grade updated successfully", false);
//            } else {
//                log.error("Grade Id does not exists Grade ID: " + gradeDto.getId());
//                return new GradeApiResponse(null, null, HttpStatus.NOT_FOUND, "Grade ID does not exists", true);
//            }
//        } catch (final org.hibernate.exception.JDBCConnectionException e) {
//            log.error("Database connectivity error against Grade ID: " + gradeDto.getId());
//            return new GradeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
//        }
//    }

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(Grade.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<Grade> audit = q.getResultList();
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
