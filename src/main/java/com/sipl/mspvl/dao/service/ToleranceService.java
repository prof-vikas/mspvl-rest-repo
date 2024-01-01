package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.List;

import javax.transaction.Transactional;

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

import com.sipl.mspvl.dao.entities.Tolerance;
import com.sipl.mspvl.dao.repositories.ToleranceRepository;
import com.sipl.mspvl.dtos.ToleranceDto;
import com.sipl.mspvl.mappers.ToleranceMapper;
import com.sipl.mspvl.response.ToleranceApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@CacheConfig(cacheNames = "toleranceService")
public class ToleranceService {
	@Autowired
	private ToleranceMapper toleranceMapper;

	@Autowired
	private ToleranceRepository toleranceRepository;

	@Autowired
	AuditReader auditReader;

	@Cacheable
	public ToleranceApiResponse getActiveTolerance() {
		log.info("<<start>>getToleranceForThreshold<<start>>");
		try {
			final Tolerance toleranceFetchedFromDb = toleranceRepository.findActiveTolerance();
			if (toleranceFetchedFromDb != null) {
				log.debug("Active Tolerance fetched from Db: " + toleranceFetchedFromDb);
				final ToleranceDto toleranceDto = toleranceMapper.mapToleranceToToleranceDto(toleranceFetchedFromDb);
				log.debug("Active Tolerance To send " + toleranceDto);
				final ToleranceApiResponse toleranceApiResponse = new ToleranceApiResponse(toleranceDto, HttpStatus.OK,
						"Tolerance Value Fetched Successfully", false);
				return toleranceApiResponse;
			}
		} catch (final Exception e) {
			log.error("Exception in getToleranceForThreshold: ", e);
		}
		log.info("<<end>>getToleranceForThreshold<<end>>");
		return new ToleranceApiResponse(null, HttpStatus.NOT_FOUND, "Tolerance Value Not Fetched Successfully", true);
	}

	@Transactional
	@CacheEvict(allEntries = true)
	public ToleranceApiResponse updateThresholdTolerance(ToleranceDto toleranceDto) {
		log.info("<<start>>updateThresholdTolerance<<start>>");
		try {
			final Tolerance activeTolerance = toleranceRepository.findActiveTolerance();
			activeTolerance.setIsActive(false);
			activeTolerance.setModifiedBy(toleranceDto.getModifiedBy());
			activeTolerance.setModifiedTime(LocalDateTime.now());
			toleranceRepository.save(activeTolerance);
			log.debug("Set Active tolerance to inactive" + activeTolerance);
			final Tolerance updatedTolerance = new Tolerance();
			updatedTolerance.setTolerance(toleranceDto.getTolerance());
			updatedTolerance.setCreatedTime(LocalDateTime.now());
			updatedTolerance.setCreatedBy(toleranceDto.getModifiedBy());
			updatedTolerance.setModifiedTime(null);
			updatedTolerance.setModifiedBy(null);
			updatedTolerance.setIsActive(true);
			final Tolerance toleranceSavedToDb = toleranceRepository.save(updatedTolerance);
			log.debug("Tolerance saved to Db" + toleranceSavedToDb);
			final ToleranceApiResponse toleranceApiResponse = new ToleranceApiResponse(
					toleranceMapper.mapToleranceToToleranceDto(toleranceSavedToDb), HttpStatus.OK,
					"Tolerance Value Updated Successfully", false);
			return toleranceApiResponse;

		} catch (final Exception e) {
			log.error("Exception in updateThresholdTolerance: ", e);
		}
		log.info("<<end>>updateThresholdTolerance<<end>>");
		return new ToleranceApiResponse(null, HttpStatus.OK, "Tolerance Value Not Updated Successfully", true);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(Tolerance.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<Tolerance> audit = q.getResultList();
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
