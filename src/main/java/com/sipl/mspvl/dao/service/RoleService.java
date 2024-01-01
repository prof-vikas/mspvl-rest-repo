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

import com.sipl.mspvl.dao.entities.Role;
import com.sipl.mspvl.dao.repositories.RoleRepository;
import com.sipl.mspvl.dtos.RoleDto;
import com.sipl.mspvl.mappers.RoleMapper;
import com.sipl.mspvl.response.RoleApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RoleService {
	@Autowired
	private RoleRepository roleRespository;

	@Autowired
	private RoleMapper roleMapper;

	@Autowired
	AuditReader auditReader;

	public RoleApiResponse getAll() {
		try {
			log.info("Role getAll endpoint");
			final List<Role> roleFetchFromDb = (List<Role>) roleRespository.findAll();
			log.debug("Role getAll response: " + roleFetchFromDb);
			if (!roleFetchFromDb.isEmpty()) {
				return new RoleApiResponse(null, roleMapper.mapRoleToRoleDtos(roleFetchFromDb), HttpStatus.OK,
						"Role list found", false);
			} else {
				log.info("Role getAll: no records found");
				return new RoleApiResponse(null, null, HttpStatus.NOT_FOUND, "Role list Not found", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Role getAll JDBCConnectionException: ", e);// TODO
		} catch (final Exception e) {
			log.error("Role getAll Exception: ", e);
		}
		return new RoleApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public RoleApiResponse getById(Integer id) {
		log.info("In Role getById method ID: " + id);
		try {
			final Optional<Role> roleFetchedFromDb = roleRespository.findById(id);
			log.debug("Role getById response: " + roleFetchedFromDb);
			if (roleFetchedFromDb.isPresent()) {
				final RoleDto roleDto = roleMapper.mapRoleToRoleDto(roleFetchedFromDb.get());
				log.info("Sending roleFetchedFromDb response: " + roleDto);
				return new RoleApiResponse(roleDto, null, HttpStatus.OK, "Role fetched" + id, false);
			} else {
				return new RoleApiResponse(null, null, HttpStatus.NOT_FOUND, "Role doesn't exists", true);
			}
		} catch (final org.hibernate.exception.JDBCConnectionException e) {
			log.error("Role getAll JDBCConnectionException:", e);
		} catch (final Exception e) {
			log.error("Role getAll Exception: ", e);
		}
		return new RoleApiResponse(null, null, HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", true);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(Role.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<Role> audit = q.getResultList();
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
