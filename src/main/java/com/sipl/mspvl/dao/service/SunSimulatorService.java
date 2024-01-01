package com.sipl.mspvl.dao.service;

import java.util.List;
import java.util.Optional;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.repositories.SunSimulatorRespository;
import com.sipl.mspvl.dtos.SunSimulatorDto;
import com.sipl.mspvl.mappers.SunSimulatorMapper;
import com.sipl.mspvl.response.SunSimulatorApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SunSimulatorService {
	@Autowired
	private SunSimulatorRespository sunSimulatorRespository;

	@Autowired
	private SunSimulatorMapper sunSimulatorMapper;

	@Autowired
	AuditReader auditReader;

	public SunSimulatorApiResponse getAll() {
		log.info("SunSimulator getAll endpoint");
		try {
			final List<SunSimulator> sunSimulatorList = (List<SunSimulator>) sunSimulatorRespository.findAll();
			log.debug("SunSimulator getAll response from DB: " + sunSimulatorList);
			if (!sunSimulatorList.isEmpty()) {
				final SunSimulatorApiResponse sunSimulatorApiResponse = new SunSimulatorApiResponse(null,
						sunSimulatorMapper.mapSunSimulatorsToSunSimulatorDtos(sunSimulatorList), HttpStatus.OK,
						"SunSimulator list found", false);
				log.info("Sending SunSimulator getAll response: " + sunSimulatorApiResponse);
				return sunSimulatorApiResponse;
			} else {
				log.info("Sending SunSimulator getAll response: no records found");
				return new SunSimulatorApiResponse(null, null, HttpStatus.NOT_FOUND, "SunSimulator list Not found",
						true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("SunSimulator getAll JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("SunSimulator getAll Exception: ", e);
		}
		return new SunSimulatorApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public SunSimulatorApiResponse updateSunSimulatorStatus(SunSimulatorDto sunSimulatorDtoFromUpdateService) {
		try {
			log.info("Sun Sim Update endpoint called: " + sunSimulatorDtoFromUpdateService);
			final Optional<SunSimulator> optionalSunSimulatorCodeFetchedFromDb = sunSimulatorRespository
					.findById(sunSimulatorDtoFromUpdateService.getId());
			if (optionalSunSimulatorCodeFetchedFromDb.isPresent()) {
				final SunSimulator sunSimulatorCodeFetchedFromDb = optionalSunSimulatorCodeFetchedFromDb.get();
				if (sunSimulatorDtoFromUpdateService.isSunSimulatorOnline() != sunSimulatorCodeFetchedFromDb
						.isSunSimulatorOnline()) {
					sunSimulatorCodeFetchedFromDb
							.setSunSimulatorOnline(sunSimulatorDtoFromUpdateService.isSunSimulatorOnline());
					final SunSimulator sunSimulatorUpdatedToDb = sunSimulatorRespository
							.save(sunSimulatorCodeFetchedFromDb);
					log.info("SunSimulator details updated " + sunSimulatorCodeFetchedFromDb);
					return new SunSimulatorApiResponse(
							sunSimulatorMapper.mapSunSimulatorToSunSimulatorDto(sunSimulatorUpdatedToDb), null,
							HttpStatus.OK, "SunSimulator updated successfully", false);
				} else {
					log.info("SunSimulator details updated " + sunSimulatorCodeFetchedFromDb);
					return new SunSimulatorApiResponse(null, null, HttpStatus.OK, "SunSimulator already updated",
							false);
				}
			} else {
				log.info(
						"SunSimulator Id does not exists SunSimulator ID: " + sunSimulatorDtoFromUpdateService.getId());
				return new SunSimulatorApiResponse(null, null, HttpStatus.NOT_FOUND, "SunSimulator ID does not exists",
						false);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error(
					"Database connectivity error against SunSimulator ID: " + sunSimulatorDtoFromUpdateService.getId());
			return new SunSimulatorApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
		}
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(SunSimulator.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<SunSimulator> audit = q.getResultList();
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
