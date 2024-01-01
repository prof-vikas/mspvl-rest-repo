package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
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

import com.sipl.mspvl.dao.entities.VisualDefectCode;
import com.sipl.mspvl.dao.repositories.VisualDefectCodeRespository;
import com.sipl.mspvl.dtos.VisualDefectCodeDto;
import com.sipl.mspvl.mappers.VisualDefectCodeMapper;
import com.sipl.mspvl.response.VisualDefectCodeApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@CacheConfig(cacheNames = "visualdefectcode")
public class VisualDefectCodeService {
	@Autowired
	private VisualDefectCodeRespository visualDefectCodeRespository;

	@Autowired
	private VisualDefectCodeMapper visualDefectCodeMapper;

	@Autowired
	AuditReader auditReader;

	@CacheEvict(allEntries = true)
	public VisualDefectCodeApiResponse add(VisualDefectCodeDto visualDefectCodeDtoToBeAdded) {
		try {
			log.info("In VisualDefectCodeAdd method : " + visualDefectCodeDtoToBeAdded);
			final VisualDefectCode visualDefectCodeFetchedFromDb = visualDefectCodeRespository
					.fetchVisualDefectCodeByCodeName(visualDefectCodeDtoToBeAdded.getCode());
			log.debug("VisualDefectCodeAdd method response: " + visualDefectCodeFetchedFromDb);
			if (visualDefectCodeFetchedFromDb != null) {
				if (!visualDefectCodeFetchedFromDb.getActive()) {
					visualDefectCodeFetchedFromDb.setActive(true);
					visualDefectCodeFetchedFromDb.setDescription(visualDefectCodeDtoToBeAdded.getDescription());
					final VisualDefectCode activatedVisualDefectCode = visualDefectCodeRespository
							.save(visualDefectCodeFetchedFromDb);
					log.info("Activated visual Defect Code : " + activatedVisualDefectCode);
					return new VisualDefectCodeApiResponse(
							visualDefectCodeMapper.mapVisualDefectCodeToVisualDefectCodeDto(activatedVisualDefectCode),
							null, HttpStatus.CREATED, "VisualDefectCode added successfully", false);
				} else {
					log.error("VisualDefectCode already exists : " + visualDefectCodeDtoToBeAdded);
					return new VisualDefectCodeApiResponse(null, null, HttpStatus.ALREADY_REPORTED,
							"VisualDefectCode already exists", true);
				}
			} else {
				VisualDefectCode visualDefectCodeMappedFromUi = visualDefectCodeMapper
						.mapVisualDefectCodeDtoToVisualDefectCode(visualDefectCodeDtoToBeAdded);
				visualDefectCodeMappedFromUi.setActive(true);
				visualDefectCodeMappedFromUi.setCreationTime(LocalDateTime.now());
				VisualDefectCode visualDefectCodeSaveToDb = visualDefectCodeRespository
						.save(visualDefectCodeMappedFromUi);
				log.info("visual Defect Code Saved to Db :" + visualDefectCodeSaveToDb);
				return new VisualDefectCodeApiResponse(
						visualDefectCodeMapper.mapVisualDefectCodeToVisualDefectCodeDto(visualDefectCodeSaveToDb), null,
						HttpStatus.CREATED, "VisualDefectCode added successfully", false);

			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Database connectivity error,Name: " + visualDefectCodeDtoToBeAdded.getCode() + ", Error: ", e);
		}
		return new VisualDefectCodeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@Cacheable
	public VisualDefectCodeApiResponse getAll() {
		log.info("VisualDefectCode getAll endpoint");
		try {
			final List<VisualDefectCode> visualDefectCodeList = (List<VisualDefectCode>) visualDefectCodeRespository
					.findAll();
			log.debug("VisualDefectCode getAll response from DB: " + visualDefectCodeList);

			// Sort the visual defect codes in ascending order
			Collections.sort(visualDefectCodeList, new Comparator<VisualDefectCode>() {
				@Override
				public int compare(VisualDefectCode vdc1, VisualDefectCode vdc2) {
					String code1 = vdc1.getCode();
					String code2 = vdc2.getCode();

					int minLength = Math.min(code1.length(), code2.length());

					for (int i = 0; i < minLength; i++) {
						char char1 = code1.charAt(i);
						char char2 = code2.charAt(i);

						if (Character.isLetter(char1) && Character.isLetter(char2)) {
							// Both characters are letters
							int charComparison = Character.compare(char1, char2);
							if (charComparison != 0) {
								return charComparison;
							}
						} else if (Character.isDigit(char1) && Character.isDigit(char2)) {
							// Both characters are digits
							String num1 = extractNumber(code1.substring(i));
							String num2 = extractNumber(code2.substring(i));

							int numComparison = Integer.compare(Integer.parseInt(num1), Integer.parseInt(num2));
							if (numComparison != 0) {
								return numComparison;
							}
						} else {
							// Characters have different types (letter vs digit)
							// Sort letters before digits
							return Character.isLetter(char1) ? -1 : 1;
						}
					}

					// If both codes are identical up to the minLength, the shorter code should come
					// first
					return Integer.compare(code1.length(), code2.length());
				}

				private String extractNumber(String str) {
					StringBuilder number = new StringBuilder();
					for (char c : str.toCharArray()) {
						if (Character.isDigit(c)) {
							number.append(c);
						} else {
							break;
						}
					}
					return number.toString();
				}
			});

			if (!visualDefectCodeList.isEmpty()) {
				final VisualDefectCodeApiResponse visualDefectCodeApiResponse = new VisualDefectCodeApiResponse(null,
						visualDefectCodeMapper.mapVisualDefectCodesToVisualDefectCodeDtos(visualDefectCodeList),
						HttpStatus.OK, "VisualDefectCode list found", false);
				log.debug("Sending Grade getAll response: " + visualDefectCodeApiResponse);
				return visualDefectCodeApiResponse;
			} else {
				log.info("VisualDefectCode getAll: no records found in DB");
				return new VisualDefectCodeApiResponse(null, null, HttpStatus.NOT_FOUND,
						"VisualDefectCode list Not found", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("VisualDefectCode getAll JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("VisualDefectCode getAll Exception: ", e);
		}
		return new VisualDefectCodeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@Cacheable
	public VisualDefectCodeApiResponse getById(int visualDefectCodeId) {
		log.info("In getById method ID: " + visualDefectCodeId);
		try {
			final Optional<VisualDefectCode> visualDefectIdFetchedFromDb = visualDefectCodeRespository
					.findById(visualDefectCodeId);
			log.debug("VisualDefectCode getById response: " + visualDefectIdFetchedFromDb);
			if (visualDefectIdFetchedFromDb.isPresent()) {
				final VisualDefectCodeDto visualDefectCodeDto = visualDefectCodeMapper
						.mapVisualDefectCodeToVisualDefectCodeDto(visualDefectIdFetchedFromDb.get());
				log.info("Sending visualDefectIdFetchedFromDb response: " + visualDefectCodeDto);
				return new VisualDefectCodeApiResponse(visualDefectCodeDto, null, HttpStatus.OK,
						"VisualDefectCodeId fetched" + visualDefectCodeId, false);
			} else {
				log.info("VisualDefectCode getById DoesNotExists: " + visualDefectCodeId);
				return new VisualDefectCodeApiResponse(null, null, HttpStatus.NOT_FOUND,
						"VisualDefectCodeId doesn't exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("VisualDefectCode getAll JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("VisualDefectCode getAll Exception: ", e);
		}
		return new VisualDefectCodeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@CacheEvict(allEntries = true)
	public VisualDefectCodeApiResponse deleteById(int visualDefectCodeId) {
		log.info("In visualDefectCode deleteById method ID: : " + visualDefectCodeId);
		try {
			final Optional<VisualDefectCode> visualDefectIdFetchedFromDb = visualDefectCodeRespository
					.findById(visualDefectCodeId);
			log.debug("VisualDefectCode deleteById response: " + visualDefectIdFetchedFromDb);
			if (visualDefectIdFetchedFromDb.isPresent()) {
				VisualDefectCode visualDefectCodeFetchedFromDb = visualDefectIdFetchedFromDb.get();
				visualDefectCodeFetchedFromDb.setActive(false);
				visualDefectCodeRespository.save(visualDefectCodeFetchedFromDb);
				final VisualDefectCodeDto visualDefectCodeDto = visualDefectCodeMapper
						.mapVisualDefectCodeToVisualDefectCodeDto(visualDefectIdFetchedFromDb.get());

				log.info("Sending updated visualDefectIdFetchedFromDb response: " + visualDefectCodeDto);
				return new VisualDefectCodeApiResponse(visualDefectCodeDto, null, HttpStatus.OK,
						"VisualDefectCodeId deleted successfully", false);
			} else {
				log.info("VisualDefectCode getById DoesNotExists: " + visualDefectCodeId);
				return new VisualDefectCodeApiResponse(null, null, HttpStatus.NOT_FOUND,
						"VisualDefectCodeId doesn't exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("VisualDefectCode getAll JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("VisualDefectCode getAll Exception: ", e);
		}
		return new VisualDefectCodeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(VisualDefectCode.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<VisualDefectCode> audit = q.getResultList();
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
