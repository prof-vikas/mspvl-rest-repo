package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.ThresholdParameterMasters;
import com.sipl.mspvl.dao.entities.WattageTechnologyMaster;
import com.sipl.mspvl.dao.repositories.ThresholdParameterMasterRepository;
import com.sipl.mspvl.dao.repositories.WattageTechnologyMasterRepository;
import com.sipl.mspvl.dtos.ThresholdMasterDto;
import com.sipl.mspvl.mappers.ThresholdMasterMapper;
import com.sipl.mspvl.response.ThresholdMasterApiResponse;

import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ThresholdMasterService {
	@Autowired
	private ThresholdParameterMasterRepository thresholdParameterMasterRepository;
	@Autowired
	private ThresholdMasterMapper thresholdMasterMapper;
	@Autowired
	private WattageTechnologyMasterRepository wattageTechnologyMasterRepository;

	@Autowired
	AuditReader auditReader;

	public ThresholdMasterApiResponse getThresholdParametersValueBasedOnTechnology(Integer wattage, String technology) {
		log.info("<<start>>getThresholdParametersValueBasedOnTechnology<<start>>");
		try {
			log.debug("Wattage and Technology Name is " + wattage + technology);
			List<ThresholdParameterMasters> thresholdParameterFetchedFromDb = thresholdParameterMasterRepository
					.getActiveThresholdParameterValue(wattage, technology);
			log.debug("Threshold value fetched from Database based on Wattage and Technology "
					+ thresholdParameterFetchedFromDb);

			if (thresholdParameterFetchedFromDb != null && thresholdParameterFetchedFromDb.size() != 0) {
				log.debug("Threshold value fetched from Database based on Wattage and Technology "
						+ thresholdParameterFetchedFromDb.size());
				List<ThresholdMasterDto> dataToSend = thresholdMasterMapper
						.mapThresholdParameterMastersToThresholdMasterDto(thresholdParameterFetchedFromDb);
				log.debug("Threshold value to be send based on Wattage and Technology" + dataToSend);
				return new ThresholdMasterApiResponse(dataToSend, HttpStatus.OK,
						"Threshold Value Based on Wattage and Technology Found", false);
			}
		} catch (final Exception e) {
			log.error("Exception in getToleranceForThreshold: ", e);
		}
		log.info("<<end>>getThresholdParametersValueBasedOnTechnology<<end>>");
		return new ThresholdMasterApiResponse(null, HttpStatus.NOT_FOUND,
				"Threshold Value Based on Wattage and Technology Not Found", true);
	}

	@Transactional
	@Synchronized
	public ThresholdMasterApiResponse updateThresholdParametersValueBasedOnTechnology(
			List<ThresholdMasterDto> thresholdMasterDto) {
		log.info("<<start>>updateThresholdParametersValueBasedOnTechnology<<start>>");
		List<ThresholdMasterDto> dataTosaved = new ArrayList<ThresholdMasterDto>();
		try {
			log.debug("Threshold Value Received Is " + thresholdMasterDto);

			// old records should be disable
			for (ThresholdMasterDto thresholdParameterMasters : thresholdMasterDto) {
				List<ThresholdParameterMasters> existingData = thresholdParameterMasterRepository
						.findActiveThresholdValueBasedOnKey(thresholdParameterMasters.getWattageId(),
								thresholdParameterMasters.getKeyElement());
				if (existingData.size() > 0 || !existingData.isEmpty()) {
					for (ThresholdParameterMasters parameterMasters : existingData) {
						parameterMasters.setIsActive(false);
						parameterMasters.setModifiedBy(thresholdParameterMasters.getModifiedBy());
						parameterMasters.setModifiedTime(LocalDateTime.now());
						thresholdParameterMasterRepository.save(parameterMasters);
					}
				}
			}

			for (ThresholdMasterDto thresholdParameterMasters : thresholdMasterDto) {
				ThresholdMasterDto threholdSavedTodb = new ThresholdMasterDto();
				threholdSavedTodb.setIsDeleted(false);
				threholdSavedTodb.setKeyElement(thresholdParameterMasters.getKeyElement());
				threholdSavedTodb.setTechnology(thresholdParameterMasters.getTechnology());
				threholdSavedTodb.setWattageId(thresholdParameterMasters.getWattageId());
				threholdSavedTodb.setWattage(thresholdParameterMasters.getWattage());
				threholdSavedTodb.setValue(thresholdParameterMasters.getValue());
				threholdSavedTodb.setCreatedTime(LocalDateTime.now());
				threholdSavedTodb.setIsEnabled(thresholdParameterMasters.getIsEnabled());
				threholdSavedTodb.setCreatedBy(thresholdParameterMasters.getModifiedBy());
				threholdSavedTodb.setIsActive(true);
				dataTosaved.add(threholdSavedTodb);
			}
			log.debug("ThresholdParameter to save  Db Is  " + dataTosaved);
			final List<ThresholdParameterMasters> thresholddataToConvert = thresholdMasterMapper
					.mapThresholdMasterDtoToThresholdParameterMasters(dataTosaved);
			log.debug("ThresholdParameter Received Is " + thresholddataToConvert);
			final Iterable<ThresholdParameterMasters> thresholdParameterSavedToDb = thresholdParameterMasterRepository
					.saveAll(thresholddataToConvert);
			log.debug("ThresholdParameter saved to Db " + thresholdParameterSavedToDb);
			return new ThresholdMasterApiResponse(
					thresholdMasterMapper.mapThresholdParameterToThresholdMasterDto(thresholdParameterSavedToDb),
					HttpStatus.OK, "Threshold Value Based on Wattage and Technology  Updated", false);
		} catch (final Exception e) {
			log.error("Exception in updateThresholdParametersValueBasedOnTechnology: ", e);
		}
		log.info("<<end>>getThresholdParametersValueBasedOnTechnology<<end>>");
		return new ThresholdMasterApiResponse(null, HttpStatus.NOT_FOUND,
				"Threshold Value Based on Wattage and Technology Not Updated", true);
	}

	public ThresholdMasterApiResponse addThresholdDataBasedOnWattageAndTechnology(
			List<ThresholdMasterDto> thresholdMasterDto) {
		log.info("<<start>>addWattageAndTechnology<<start>>");
		List<ThresholdMasterDto> dataTosaved = new ArrayList<ThresholdMasterDto>();
		try {
			if (thresholdMasterDto != null && thresholdMasterDto.size() == 5) {
				WattageTechnologyMaster wattageDetailsFetchedFromDb = wattageTechnologyMasterRepository
						.findWattageDetailsBasedOnWattageAndTechnology(thresholdMasterDto.get(0).getWattage(),
								thresholdMasterDto.get(0).getTechnology());
				log.debug("Wattaged Details based on Wattage and Technology  Is  " + wattageDetailsFetchedFromDb);
				if (wattageDetailsFetchedFromDb != null) {
					for (ThresholdMasterDto thresholdParameterMasters : thresholdMasterDto) {
						ThresholdMasterDto threholdSavedTodb = new ThresholdMasterDto();
						threholdSavedTodb.setId(null);
						threholdSavedTodb.setKeyElement(thresholdParameterMasters.getKeyElement());
						threholdSavedTodb.setValue(thresholdParameterMasters.getValue());
						threholdSavedTodb.setWattageId(wattageDetailsFetchedFromDb.getWattageId());
						threholdSavedTodb.setIsDeleted(false);
						// threholdSavedTodb.setIsLessThanThreshold(false);
						threholdSavedTodb.setCreatedBy(thresholdParameterMasters.getCreatedBy());
						threholdSavedTodb.setCreatedTime(LocalDateTime.now());
						threholdSavedTodb.setIsEnabled(thresholdParameterMasters.getIsEnabled());
						threholdSavedTodb.setIsActive(true);
						dataTosaved.add(threholdSavedTodb);
					}
				} else {
					return new ThresholdMasterApiResponse(null, HttpStatus.NOT_FOUND,
							"Wattage and Technology combination not found", true);
				}
				log.debug("ThresholdParameter based on Wattage and Technology to add is " + dataTosaved);
				final List<ThresholdParameterMasters> thresholdDataToConvert = thresholdMasterMapper
						.mapThresholdMasterDtoToThresholdParameterMasters(dataTosaved);
				log.debug("ThresholdParameter based on Wattage and Technology Received Is " + thresholdDataToConvert);
				final Iterable<ThresholdParameterMasters> thresholdParameterSavedToDb = thresholdParameterMasterRepository
						.saveAll(thresholdDataToConvert);
				log.debug("ThresholdParameter based on Wattage and Technology saved to Db "
						+ thresholdParameterSavedToDb);
				return new ThresholdMasterApiResponse(
						thresholdMasterMapper.mapThresholdParameterToThresholdMasterDto(thresholdParameterSavedToDb),
						HttpStatus.OK, "Threshold Value Based on Wattage and Technology  Added", false);
			}
		} catch (final Exception e) {
			log.error("Exception in addThresholdDataBasedOnWattageAndTechnology : ", e);
		}
		log.info("<<end>>addThresholdDataBasedOnWattageAndTechnology<<end>>");
		return new ThresholdMasterApiResponse(null, HttpStatus.NOT_FOUND,
				"Threshold Value Based on Wattage and Technology Not Added", true);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(ThresholdParameterMasters.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<ThresholdParameterMasters> audit = q.getResultList();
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
