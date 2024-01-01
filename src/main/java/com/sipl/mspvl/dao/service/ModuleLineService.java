package com.sipl.mspvl.dao.service;

import java.util.List;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.ModuleLine;
import com.sipl.mspvl.dao.repositories.ModuleLineRespository;
import com.sipl.mspvl.mappers.ModuleLineMapper;
import com.sipl.mspvl.response.ModuleLineApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@CacheConfig(cacheNames = "modulelineservice")
public class ModuleLineService {
	@Autowired
	private ModuleLineMapper moduleLineMapper;

	@Autowired
	private ModuleLineRespository moduleLineRespository;

	@Autowired
	AuditReader auditReader;

	@Cacheable
	public ModuleLineApiResponse getAll() {
		log.info("ModuleLine getAll endpoint");
		try {
			final List<ModuleLine> moduleLineList = (List<ModuleLine>) moduleLineRespository.findAll();

			log.debug("ModuleLine getAll response from DB: " + moduleLineList);
			if (!moduleLineList.isEmpty()) {
				final ModuleLineApiResponse moduleLineApiResponse = new ModuleLineApiResponse(null,
						moduleLineMapper.mapModuleLinesToModuleLineDtos(moduleLineList), HttpStatus.OK,
						"ModuleLine list found", false);
				log.info("Sending ModuleLine getAll response: " + moduleLineApiResponse);
				return moduleLineApiResponse;
			} else {
				return new ModuleLineApiResponse(null, null, HttpStatus.NOT_FOUND, "ModuleLine list Not found", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("ModuleLine getAll JDBCConnectionException: ", e);
		} catch (final Exception e) {
			log.error("ModuleLine getAll JDBCConnectionException: ", e);
		}
		return new ModuleLineApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(ModuleLine.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<ModuleLine> audit = q.getResultList();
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
