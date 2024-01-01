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

import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dao.repositories.ElectricalDefectCodeRespository;
import com.sipl.mspvl.dtos.ElectricalDefectCodeDto;
import com.sipl.mspvl.mappers.ElectricalDefectCodeMapper;
import com.sipl.mspvl.response.ElectricalDefectCodeApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@CacheConfig(cacheNames = "electricaldefectcode")
public class ElectricalDefectCodeService {
	@Autowired
	private ElectricalDefectCodeRespository electricalDefectCodeRespository;

	@Autowired
	private ElectricalDefectCodeMapper electricalDefectCodeMapper;

	@Autowired
	AuditReader auditReader;

	@Cacheable
	public ElectricalDefectCodeApiResponse getAll() {
		try {
			log.info("ElectricalDefectCode getAll endpoint");
			final List<ElectricalDefectCode> electricalDefectCodeList = (List<ElectricalDefectCode>) electricalDefectCodeRespository
					.findAll();
			log.debug("ElectricalDefectCode getAll response: " + electricalDefectCodeList);
			if (null != electricalDefectCodeList) {
				// Sort the electrical defect codes in ascending order
				Collections.sort(electricalDefectCodeList, new Comparator<ElectricalDefectCode>() {
					@Override
					public int compare(ElectricalDefectCode edc1, ElectricalDefectCode edc2) {
						String code1 = edc1.getCode();
						String code2 = edc2.getCode();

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

				final ElectricalDefectCodeApiResponse electricalDefectCodeApiResponse = new ElectricalDefectCodeApiResponse(
						null, electricalDefectCodeMapper.mapElectricalDefectCodesToElectricalDefectCodeDtos(
								electricalDefectCodeList),
						HttpStatus.OK, "ElectricalDefectCode list found", false);
				log.debug("Sending getAll response: " + electricalDefectCodeApiResponse);
				return electricalDefectCodeApiResponse;
			}
			log.info("ElectricalDefectCode getAll: no records found");
			return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.NOT_FOUND,
					"ElectricalDefectCode list Not found", true);
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("ElectricalDefectCode getAll JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("ElectricalDefectCode getAll Exception: ", e);
		}
		return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@Cacheable
	public ElectricalDefectCodeApiResponse getById(int electricalDefectCodeId) {
		log.info("In ElectricalDefectCode getById method ID: " + electricalDefectCodeId);
		try {
			final Optional<ElectricalDefectCode> electricalDefectCodeIdFetchedFromDb = electricalDefectCodeRespository
					.findById(electricalDefectCodeId);
			log.debug("ElectricalDefectCode getById response: " + electricalDefectCodeIdFetchedFromDb);
			if (electricalDefectCodeIdFetchedFromDb.isPresent()) {
				final ElectricalDefectCodeDto electricalDefectCodeDto = electricalDefectCodeMapper
						.mapElectricalDefectCodeToElectricalDefectCodeDto(electricalDefectCodeIdFetchedFromDb.get());
				log.debug("Sending ElectricalDefectCodeIdFetchedFromDb response: " + electricalDefectCodeDto);
				return new ElectricalDefectCodeApiResponse(electricalDefectCodeDto, null, HttpStatus.OK,
						"ElectricalDefectCodeId fetched", false);
			} else {
				return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.NOT_FOUND,
						"ElectricalDefectCodeId doesn't exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("ElectricalDefectCode getAll JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("ElectricalDefectCode getAll Exception: ", e);
		}
		return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@CacheEvict(allEntries = true)
	public ElectricalDefectCodeApiResponse add(ElectricalDefectCodeDto electricalDefectCodeDtoToBeAdded) {
		try {
			log.info("In ElectricalDefectCode AddEndpointCalled : " + electricalDefectCodeDtoToBeAdded);
			final ElectricalDefectCode electricalDefectCodeFetchedFromDb = electricalDefectCodeRespository
					.findElectricalDefectByCode(electricalDefectCodeDtoToBeAdded.getCode());
			log.info("ElectricalDefectCode from Database is " + electricalDefectCodeFetchedFromDb);
			if (electricalDefectCodeFetchedFromDb != null) {
				if (!electricalDefectCodeFetchedFromDb.getActive()) {
					electricalDefectCodeFetchedFromDb.setActive(true);
					electricalDefectCodeFetchedFromDb.setDescription(electricalDefectCodeDtoToBeAdded.getDescription());
					final ElectricalDefectCode activatedElectricalDefectCode = electricalDefectCodeRespository
							.save(electricalDefectCodeFetchedFromDb);
					log.debug("Activated ElectricalDefectCode : " + activatedElectricalDefectCode);
					return new ElectricalDefectCodeApiResponse(
							electricalDefectCodeMapper
									.mapElectricalDefectCodeToElectricalDefectCodeDto(activatedElectricalDefectCode),
							null, HttpStatus.CREATED, "ElectricalDefectCode added successfully", false);
				} else
					log.error("Grade already exists : " + electricalDefectCodeDtoToBeAdded);
				return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.ALREADY_REPORTED,
						"ElectricalDefectCode already exists", true);

			} else {

				ElectricalDefectCode electricalDefectCodeMappedFromUi = electricalDefectCodeMapper
						.mapElectricalDefectCodeDtoToElectricalDefectCode(electricalDefectCodeDtoToBeAdded);
				electricalDefectCodeMappedFromUi.setActive(true);
				electricalDefectCodeMappedFromUi.setCreationTime(LocalDateTime.now());
				ElectricalDefectCode electricalDefectCodeSavedToDb = electricalDefectCodeRespository
						.save(electricalDefectCodeMappedFromUi);
				log.info(" Electrical Defect Code Saved  to Db : " + electricalDefectCodeSavedToDb);
				return new ElectricalDefectCodeApiResponse(
						electricalDefectCodeMapper
								.mapElectricalDefectCodeToElectricalDefectCodeDto(electricalDefectCodeSavedToDb),
						null, HttpStatus.CREATED, "ElectricalDefectCode added successfully", false);

			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Database connectivity error,Name: " + ", Error: ", e);
		}
		return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

//    @CacheEvict(allEntries = true)
//    public ElectricalDefectCodeApiResponse updateElectricalDefectCode(ElectricalDefectCodeDto electricalDefectCodeDto) {
//        try {
//            final Optional<ElectricalDefectCode> optionalElectricalDefectCodeFetchedFromDb = electricalDefectCodeRespository
//                    .findById(electricalDefectCodeDto.getId());
//            if (optionalElectricalDefectCodeFetchedFromDb.isPresent()) {
//                ElectricalDefectCode electricalDefectCodeFetchedFromDb = optionalElectricalDefectCodeFetchedFromDb
//                        .get();
//                electricalDefectCodeFetchedFromDb.setCode(electricalDefectCodeDto.getCode());
//                electricalDefectCodeFetchedFromDb.setDescription(electricalDefectCodeDto.getDescription());
//                final ElectricalDefectCode electricalDefectCodeUpdatedToDb = electricalDefectCodeRespository
//                        .save(electricalDefectCodeFetchedFromDb);
//                log.info("ElectricalDefectCode details updated " + electricalDefectCodeUpdatedToDb);
//                return new ElectricalDefectCodeApiResponse(
//                        electricalDefectCodeMapper
//                                .mapElectricalDefectCodeToElectricalDefectCodeDto(electricalDefectCodeUpdatedToDb),
//                        null, HttpStatus.OK, "ElectricalDefectCode updated successfully", false);
//            } else {
//                log.error("ElectricalDefectCode Id does not exists ElectricalDefectCode ID"
//                        );
//                return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.NOT_FOUND,
//                        "ElectricalDefectCode ID does not exists", true);
//            }
//        } catch (final org.hibernate.exception.JDBCConnectionException e) {
//            log.error(
//                    "Database connectivity error against ElectricalDefectCode ID: " + electricalDefectCodeDto.getId());
//            return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error",
//                    true);
//        }
//    }

	@CacheEvict(allEntries = true)
	public ElectricalDefectCodeApiResponse deleteById(int electricalDefectCodeId) {
		log.info("In ElectricalDefectCode deleteById method ID: " + electricalDefectCodeId);
		try {
			final Optional<ElectricalDefectCode> electricalDefectCodeIdFetchedFromDb = electricalDefectCodeRespository
					.findById(electricalDefectCodeId);
			log.debug("ElectricalDefectCode deleteById response: " + electricalDefectCodeIdFetchedFromDb);
			if (electricalDefectCodeIdFetchedFromDb.isPresent()) {
				ElectricalDefectCode electricalDefectCodeFromDb = electricalDefectCodeIdFetchedFromDb.get();
				electricalDefectCodeFromDb.setActive(false);
				electricalDefectCodeRespository.save(electricalDefectCodeFromDb);
				log.info("Updated ELectricalDefectCode with id: " + electricalDefectCodeId + ", active set to false");
				final ElectricalDefectCodeDto electricalDefectCodeDto = electricalDefectCodeMapper
						.mapElectricalDefectCodeToElectricalDefectCodeDto(electricalDefectCodeFromDb);
				log.info("Sending updated ElectricalDefectCodeIdFetchedFromDb response: " + electricalDefectCodeDto);
				return new ElectricalDefectCodeApiResponse(electricalDefectCodeDto, null, HttpStatus.OK,
						"ElectricalDefectCodeId deleted successfully", false);
			} else {
				return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.NOT_FOUND,
						"ElectricalDefectCodeId doesn't exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("ElectricalDefectCode getAll JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("ElectricalDefectCode getAll Exception: ", e);
		}
		return new ElectricalDefectCodeApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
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
