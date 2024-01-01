package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.List;

import javax.transaction.Transactional;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.config.ThresholdParamtersConfig;
import com.sipl.mspvl.dao.entities.ThresholdParameter;
import com.sipl.mspvl.dao.repositories.ThresholdParameterRepository;
import com.sipl.mspvl.dtos.ThresholdParameterDto;
import com.sipl.mspvl.mappers.ThresholdParameterMapper;
import com.sipl.mspvl.response.ThresholdApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ThresholdSerivce {
	@Autowired
	private ThresholdParameterRepository thresholdParameterRepository;

	@Autowired
	private ThresholdParameterMapper thresholdParameterMapper;

	@Autowired
	private ThresholdParamtersConfig thresholdParamtersConfig;

	@Autowired
	AuditReader auditReader;

	@Transactional
	@CacheEvict(value = "ThresholdParameter", allEntries = true)
	public ThresholdApiResponse updateThresholdParameterValue(ThresholdParameterDto thresholdParameterDto) {
		log.info("<<start>>updateThresholdParameterValue<<start>>");
		try {
			final ThresholdParameter activethresholdParameterFetchedFromDb = thresholdParameterRepository
					.findActiveThresholdValue();
			activethresholdParameterFetchedFromDb.setModifiedBy(thresholdParameterDto.getModifiedBy());
			activethresholdParameterFetchedFromDb.setModifiedTime(LocalDateTime.now());
			activethresholdParameterFetchedFromDb.setIsActive(false);
			thresholdParameterRepository.save(activethresholdParameterFetchedFromDb);
			log.debug("Set Active Threshold to inactive" + activethresholdParameterFetchedFromDb);

			final ThresholdParameter updateActivethresholdParameterFetchedFromDb = thresholdParameterMapper
					.mapThresholdParameterDtoToThresholdParameter(thresholdParameterDto);
			updateActivethresholdParameterFetchedFromDb.setCreatedTime(LocalDateTime.now());
			updateActivethresholdParameterFetchedFromDb.setCreatedBy(thresholdParameterDto.getModifiedBy());
			updateActivethresholdParameterFetchedFromDb.setModifiedTime(null);
			updateActivethresholdParameterFetchedFromDb.setModifiedBy(null);
			updateActivethresholdParameterFetchedFromDb.setIsActive(true);
			updateActivethresholdParameterFetchedFromDb.setId(null);
			final ThresholdParameter thresholdParameterSavedToDb = thresholdParameterRepository
					.save(updateActivethresholdParameterFetchedFromDb);
			thresholdParamtersConfig.updateThresholdParametersInConfig(thresholdParameterSavedToDb);
			log.debug("ThresholdParameter saved to Db" + thresholdParameterSavedToDb);
			final ThresholdApiResponse thresholdApiResponse = new ThresholdApiResponse(
					thresholdParameterMapper.mapThresholdParameterToThresholdParameterDto(thresholdParameterSavedToDb),
					HttpStatus.OK, "Threshold Value Updated Successfully", false);
			return thresholdApiResponse;
		} catch (final Exception e) {
			log.error("Exception in updateThresholdParameterValue: ", e);
		}
		log.info("<<end>>updateThresholdParameterValue<<end>>");
		return new ThresholdApiResponse(null, HttpStatus.OK, "Threshold Value Not Updated Successfully", true);
	}

	@Cacheable(value = "ThresholdParameter")
	public ThresholdApiResponse getThresholdParameters() {
		log.info("<<start>>getThresholdParameters<<start>>");
		try {
			final ThresholdParameter thresholdParameterFetchFromDb = thresholdParameterRepository
					.findActiveThresholdValue();
			log.debug("Thrshold value fetched is " + thresholdParameterFetchFromDb);
			if (thresholdParameterFetchFromDb != null) {
				final ThresholdApiResponse thresholdApiResponse = new ThresholdApiResponse(
						thresholdParameterMapper
								.mapThresholdParameterToThresholdParameterDto(thresholdParameterFetchFromDb),
						HttpStatus.OK, "Threshold Value Fetched Successfully", false);
				return thresholdApiResponse;
			} else {
				return new ThresholdApiResponse(null, HttpStatus.NOT_FOUND, "Threshold Value Not Fetched Successfully",
						true);
			}
		} catch (final Exception e) {
			log.error("Exception in getThresholdParameters: ", e);
		}
		log.info("<<end>>updateThresholdParameterValue<<end>>");
		return new ThresholdApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", true);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(ThresholdParameter.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<ThresholdParameter> audit = q.getResultList();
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