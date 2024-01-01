package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.WattageTechnologyMaster;
import com.sipl.mspvl.dao.repositories.WattageTechnologyMasterRepository;
import com.sipl.mspvl.dtos.WattageTechnologyMasterDto;
import com.sipl.mspvl.mappers.WattageTechnologyMasterMapper;
import com.sipl.mspvl.response.TechnologyApiResponse;
import com.sipl.mspvl.response.WattageApiResponse;
import com.sipl.mspvl.response.WattageTechnologyMasterApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
//@CacheConfig(cacheNames = "wattageMasterService")
public class WattageTechnologyMasterService {
	@Autowired
	private WattageTechnologyMasterRepository wattageTechnologyMasterRepository;

	@Autowired
	private WattageTechnologyMasterMapper wattageTechnologyMasterMapper;

	@Autowired
	AuditReader auditReader;

	@Cacheable("getAllTechWattageCache")
	public WattageTechnologyMasterApiResponse getAll() {
		log.info("<<start>>getThresholdParametersValueBasedOnTechnology<<start>>");
		try {
			final List<WattageTechnologyMaster> wattageTechnologyMasterList = (List<WattageTechnologyMaster>) wattageTechnologyMasterRepository
					.findAll();
			log.debug("WattageTechnology getAll response from DB: " + wattageTechnologyMasterList);
			if (!wattageTechnologyMasterList.isEmpty()) {
				final WattageTechnologyMasterApiResponse wattageTechnologyMasterApiResponse = new WattageTechnologyMasterApiResponse(
						wattageTechnologyMasterMapper
								.mapWattageTechnologyMasterToWattageTechnologyMasterdDto(wattageTechnologyMasterList),
						null, HttpStatus.OK, "WattageTechnology list found", false);
				log.debug("Sending WattageTechnology getAll response: " + wattageTechnologyMasterApiResponse);
				return wattageTechnologyMasterApiResponse;
			} else {
				log.error("WattageTechnology getAll: no records found in DB");
				return new WattageTechnologyMasterApiResponse(null, null, HttpStatus.NOT_FOUND,
						" WattageTechnology list Not found", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("WattageTechnology getAll JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("WattageTechnology getAll Exception: ", e);
		}
		log.info("<<end>>getThresholdParametersValueBasedOnTechnology<<end>>");
		return new WattageTechnologyMasterApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error",
				true);
	}

	@CacheEvict(value = { "getAllTechWattageCache", "uniqueWattagesCache",
			"uniqueTechnologiesCache" }, allEntries = true)
	public WattageTechnologyMasterApiResponse addWattageAndTechnology(
			WattageTechnologyMasterDto wattageTechnologyMasterDto) {
		log.info("<<start>>addWattageAndTechnology<<start>>");
		try {
			log.debug("Wattage and Technology To be added " + wattageTechnologyMasterDto);
			WattageTechnologyMaster wattageTechnologyFetchedFromDb = wattageTechnologyMasterRepository
					.findWattageDetailsBasedOnWattageAndTechnology(wattageTechnologyMasterDto.getWattage(),
							wattageTechnologyMasterDto.getTechnology());
			log.debug("WattageTechnology response from DB: " + wattageTechnologyFetchedFromDb);
			if (wattageTechnologyFetchedFromDb == null) {
				WattageTechnologyMaster mapWattageDtoToWattageEntity = wattageTechnologyMasterMapper
						.mapWattageTechnologyMasterdDtoToWattageTechnologyMaster(wattageTechnologyMasterDto);
				mapWattageDtoToWattageEntity.setCreatedBy(wattageTechnologyMasterDto.getCreatedBy());
				mapWattageDtoToWattageEntity.setCreatedTime(LocalDateTime.now());
				log.debug("Wattage and Technology Mapped From Dto to Entity " + mapWattageDtoToWattageEntity);
				WattageTechnologyMaster wattageTechnologyDataToBeSaved = wattageTechnologyMasterRepository
						.save(mapWattageDtoToWattageEntity);
				log.debug("Wattage and Technology Added to DB: " + wattageTechnologyDataToBeSaved);
				return new WattageTechnologyMasterApiResponse(null,
						wattageTechnologyMasterMapper
								.mapWattageTechnologyMasterToWattageTechnologyMasterDto(wattageTechnologyDataToBeSaved),
						HttpStatus.OK, "Wattage and Technology Added Successfully", true);
			}
			return new WattageTechnologyMasterApiResponse(null, null, HttpStatus.NOT_FOUND,
					"Wattage and Technology Already Exists", true);
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("WattageTechnology getAll JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("WattageTechnology getAll Exception: ", e);
		}
		log.info("<<end>>addWattageAndTechnology<<end>>");
		return new WattageTechnologyMasterApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error",
				true);
	}

	@Cacheable("uniqueWattagesCache")
	public WattageApiResponse getUniqueWattages() {
		log.info("<<start>>getUniqueWattages<<start>>");
		try {
			List<Integer> listOfWattages = wattageTechnologyMasterRepository.getUniqueWattages();
			log.debug("Unique Wattages get response from DB: " + listOfWattages);
			if (!listOfWattages.isEmpty()) {
				WattageApiResponse wattageApiResponse = new WattageApiResponse(listOfWattages, HttpStatus.OK,
						" Unique Wattages list found", false);
				log.debug("Sending Unique Wattages get response: " + wattageApiResponse);
				return wattageApiResponse;
			} else {
				log.error("Unique Wattages get: no records found in DB");
				return new WattageApiResponse(null, HttpStatus.NOT_FOUND, " Unique Wattages list Not found", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Unique Wattage get JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("Unique Wattage get Exception: ", e);
		}
		log.info("<<end>>getUniqueWattages<<end>>");
		return new WattageApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@Cacheable("uniqueTechnologiesCache")
	public TechnologyApiResponse getUniqueTechnologies() {
		log.info("<<start>>getUniqueTechnologies<<start>>");
		try {
			List<String> listOfTechnologies = wattageTechnologyMasterRepository.getUniqueTechnology();
			log.debug("Unique Technologies get response from DB: " + listOfTechnologies);
			if (!listOfTechnologies.isEmpty()) {
				TechnologyApiResponse technologyApiResponse = new TechnologyApiResponse(listOfTechnologies,
						HttpStatus.OK, "Unique Technologies list found", false);
				log.debug("Sending Unique Technologies get response: " + technologyApiResponse);
				return technologyApiResponse;
			} else {
				log.error("Unique Technologies get: no records found in DB");
				return new TechnologyApiResponse(null, HttpStatus.NOT_FOUND, " Unique Technologies list Not found",
						true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Unique Technology get JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("Unique Technology get Exception: ", e);
		}
		log.info("<<end>>getUniqueTechnologies<<end>>");
		return new TechnologyApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	@Cacheable("getAllTechWattageCache")
	public WattageTechnologyMasterApiResponse getWattageAndTechnologyDetails(Integer wattage, String technology) {
		log.info("<<start>>getWattageAndTechnologyDetails<<start>>");
		try {
			log.debug("Details to fecthed based on Wattage And Technology is " + wattage + technology);
			WattageTechnologyMaster getWattageTechnologyFetchedFromDb = wattageTechnologyMasterRepository
					.findWattageDetailsBasedOnWattageAndTechnology(wattage, technology);
			log.debug("Wattage And Technology Fecthed From Db " + getWattageTechnologyFetchedFromDb);
			if (getWattageTechnologyFetchedFromDb != null)
				return new WattageTechnologyMasterApiResponse(null,
						wattageTechnologyMasterMapper.mapWattageTechnologyMasterToWattageTechnologyMasterDto(
								getWattageTechnologyFetchedFromDb),
						HttpStatus.OK, "Details Based on Wattage and Technology Found", false);
			else {
				return new WattageTechnologyMasterApiResponse(null, null, HttpStatus.NOT_FOUND,
						"Details Based on Wattage and Technology Not Found", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Details Based on Wattage and Technology get JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("Details Based on Wattage and Technology get Exception: ", e);
		}
		log.info("<<end>>getWattageAndTechnologyDetails<<end>>");
		return new WattageTechnologyMasterApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error",
				true);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(WattageTechnologyMaster.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<WattageTechnologyMaster> audit = q.getResultList();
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
