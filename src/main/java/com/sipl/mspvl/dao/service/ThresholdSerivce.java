package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;

import javax.transaction.Transactional;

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

	@Transactional
	@CacheEvict(value = "ThresholdParameterForMSPVL", allEntries = true)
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

	@Cacheable(value = "GetThresholdParameterForMSPVL")
	public ThresholdApiResponse getThresholdParameters() {
		log.info("<<start>>getThresholdParameters<<start>>");
		try {
			final ThresholdParameter thresholdParameterFetchFromDb = thresholdParameterRepository
					.findActiveThresholdValue();
			if (thresholdParameterFetchFromDb != null) {
				log.info("Thrshold value fetched is " + thresholdParameterFetchFromDb.getId());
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
}