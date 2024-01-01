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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.GlobalThresholdParameterMaster;
import com.sipl.mspvl.dao.repositories.GlobalThresholdParameterRepository;
import com.sipl.mspvl.dtos.GlobalThresholdParameterMasterDto;
import com.sipl.mspvl.mappers.GlobalThresholdParameterMapper;
import com.sipl.mspvl.response.GlobalThresholdParameterApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class GlobalThresholdParameterService {

	@Autowired
	GlobalThresholdParameterRepository globalThresholdParameterRepository;

	@Autowired
	GlobalThresholdParameterMapper globalThresholdParameterMapper;

	@Autowired
	AuditReader auditReader;

	@Transactional
	@CacheEvict(value = "GlobalThresholdParameter", allEntries = true)
	public GlobalThresholdParameterApiResponse updateGlobalThresholdParametersValue(
			List<GlobalThresholdParameterMasterDto> globalThresholdParameterMasterDtos) {
		log.info("<<start>>updateGlobalThresholdParametersValue<<start>>");
		try {
			for (GlobalThresholdParameterMasterDto globalThresholdParameterMasterDto : globalThresholdParameterMasterDtos) {
				final GlobalThresholdParameterMaster activeGlobalThresholdParameterFetchedFromDb = globalThresholdParameterRepository
						.findActiveGlobalThresholdValueBasedOnKey(globalThresholdParameterMasterDto.getKey());
				if (activeGlobalThresholdParameterFetchedFromDb != null) {
					activeGlobalThresholdParameterFetchedFromDb
							.setModifiedBy(globalThresholdParameterMasterDto.getModifiedBy());
					activeGlobalThresholdParameterFetchedFromDb.setModifiedTime(LocalDateTime.now());
					activeGlobalThresholdParameterFetchedFromDb.setIsActive(false);
					globalThresholdParameterRepository.save(activeGlobalThresholdParameterFetchedFromDb);
					log.debug("Set Active Threshold to inactive" + activeGlobalThresholdParameterFetchedFromDb);

					final GlobalThresholdParameterMaster updateActiveGlobalthresholdParameterFetchedFromDb = globalThresholdParameterMapper
							.mapGlobalThresholdParameterDtoToGlobalThresholdParameterMaster(
									globalThresholdParameterMasterDto);
					updateActiveGlobalthresholdParameterFetchedFromDb.setCreatedTime(LocalDateTime.now());
					updateActiveGlobalthresholdParameterFetchedFromDb
							.setCreatedBy(globalThresholdParameterMasterDto.getModifiedBy());
					updateActiveGlobalthresholdParameterFetchedFromDb.setModifiedTime(null);
					updateActiveGlobalthresholdParameterFetchedFromDb.setModifiedBy(null);
					updateActiveGlobalthresholdParameterFetchedFromDb.setIsActive(true);
					updateActiveGlobalthresholdParameterFetchedFromDb.setId(null);
					final GlobalThresholdParameterMaster thresholdParameterSavedToDb = globalThresholdParameterRepository
							.save(updateActiveGlobalthresholdParameterFetchedFromDb);
					// thresholdParamtersConfig.updateThresholdParametersInConfig(thresholdParameterSavedToDb);
					log.debug("ThresholdParameter saved to Db" + thresholdParameterSavedToDb);
					final GlobalThresholdParameterApiResponse globalThresholdParameterApiResponse = new GlobalThresholdParameterApiResponse(
							null,
							globalThresholdParameterMapper
									.mapGlobalThresholdParameterMasterToGlobalThresholdParameterDto(
											thresholdParameterSavedToDb),
							HttpStatus.OK, "GlobalThreshold Value Updated Successfully", false);
					return globalThresholdParameterApiResponse;
				} else {
					return new GlobalThresholdParameterApiResponse(null, null, HttpStatus.NOT_FOUND,
							"GlobalThresholdParameter key " + globalThresholdParameterMasterDto.getKey()
									+ " not availabe",
							true);
				}
			}
		} catch (final Exception e) {
			log.error("Exception in updateGlobalThresholdParametersValue: ", e);
		}
		log.info("<<end>>updateGlobalThresholdParametersValue<<end>>");
		return new GlobalThresholdParameterApiResponse(null, null, HttpStatus.OK,
				"GlobalThreshold Value Not Updated Successfully", true);
	}

	public GlobalThresholdParameterApiResponse getGlobalThresholdParametersValue() {
		log.info("<<start>>getGlobalThresholdParametersValue<<start>>");
		try {
			final List<GlobalThresholdParameterMaster> activeGlobalThresholdParameterFetchedFromDb = globalThresholdParameterRepository
					.findAllActiveGlobalThresholdValue();
			log.debug("GlobalThrshold value fetched is " + activeGlobalThresholdParameterFetchedFromDb);
			if (activeGlobalThresholdParameterFetchedFromDb != null) {
				final GlobalThresholdParameterApiResponse globalThresholdParameterApiResponse = new GlobalThresholdParameterApiResponse(
						globalThresholdParameterMapper
								.mapGlobalThresholdParameterMasterToGlobalThresholdParameterMasterDtos(
										activeGlobalThresholdParameterFetchedFromDb),
						null, HttpStatus.OK, "GlobalThreshold Value Fetched Successfully", false);
				return globalThresholdParameterApiResponse;
			} else {
				return new GlobalThresholdParameterApiResponse(null, null, HttpStatus.NOT_FOUND,
						"GlobalThreshold Value Not Fetched Successfully", true);
			}
		} catch (final Exception e) {
			log.error("Exception in getGlobalThresholdParametersValue: ", e);
		}
		log.info("<<end>>getGlobalThresholdParametersValue<<end>>");
		return new GlobalThresholdParameterApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR,
				"Internal Server Error", true);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(GlobalThresholdParameterMaster.class, true,
					true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<GlobalThresholdParameterMaster> audit = q.getResultList();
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
