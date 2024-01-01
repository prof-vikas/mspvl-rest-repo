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

import com.sipl.mspvl.dao.entities.RfidModuleStatus;
import com.sipl.mspvl.dao.repositories.RfidModuleStatusRepository;
import com.sipl.mspvl.dao.service.sp.response.RfidStatusApiResponse;
import com.sipl.mspvl.dtos.RfidStatusModuleStatusDto;
import com.sipl.mspvl.mappers.RfidStatusModuleStatusMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RfidStatusService {

	@Autowired
	private RfidModuleStatusRepository rfidStatusModuleStatusRepository;

	@Autowired
	private RfidStatusModuleStatusMapper rfidStatusModuleStatusMapper;

	@Autowired
	AuditReader auditReader;

	public RfidStatusApiResponse getRfidStatus() {
		log.info("<<start>>getRfidStatus<<start>>");
		try {
			final RfidModuleStatus rfidModuleTransaction = rfidStatusModuleStatusRepository.getRfidStatusDetails();
			if (rfidModuleTransaction != null) {
				log.info("Rfid Status is--> " + rfidModuleTransaction.getRfidStatus());
				return new RfidStatusApiResponse(rfidStatusModuleStatusMapper
						.mapRfidModuleStatusToRfidStatusModuleStatusDto(rfidModuleTransaction), HttpStatus.FOUND,
						"Rfid  Status Found", false);
			} else {
				return new RfidStatusApiResponse(null, HttpStatus.NOT_FOUND, "Rfid Status Not Found", true);
			}
		} catch (Exception e) {
			log.error("Exception in getRfidStatus: ", e);
		}
		log.info("<<end>>getRfidStatus<<end>>");
		return new RfidStatusApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", true);
	}

	public RfidStatusApiResponse updateRfidStatus(RfidStatusModuleStatusDto rfidStatusModuleStatusDto) {
		log.info("<<start>>updateRfidStatus<<start>>");
		try {
			Optional<RfidModuleStatus> rfidModuleTransaction = rfidStatusModuleStatusRepository
					.getRfidStatusBasedOnId(rfidStatusModuleStatusDto.getId());
			if (rfidModuleTransaction.isPresent()) {
				RfidModuleStatus rfidModuleStatusToUpdate = rfidModuleTransaction.get();
				log.info("Rfid Status is--> " + rfidModuleStatusToUpdate.getRfidStatus());
				rfidModuleStatusToUpdate.setRfidStatus(rfidStatusModuleStatusDto.getRfidStatus());
				final RfidModuleStatus rfidModuleStausUpdated = rfidStatusModuleStatusRepository
						.save(rfidModuleStatusToUpdate);
				log.info("Rfid Status Updated To--> " + rfidModuleStausUpdated.getRfidStatus());
				return new RfidStatusApiResponse(rfidStatusModuleStatusMapper
						.mapRfidModuleStatusToRfidStatusModuleStatusDto(rfidModuleStausUpdated), HttpStatus.OK,
						"Rfid  Status Updated Successfully", false);
			} else {
				return new RfidStatusApiResponse(null, HttpStatus.NOT_MODIFIED, "Rfid Status Not Updated Successfully",
						true);
			}
		} catch (Exception e) {
			log.error("Exception in updateRfidStatus: ", e);
		}
		log.info("<<end>>updateRfidStatus<<end>>");
		return new RfidStatusApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", true);
	}

	public com.sipl.mspvl.dao.service.sp.response.AuditReaderResponse audit() {
		try {
			AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(RfidModuleStatus.class, true, true);
			q.add(AuditEntity.revisionType().eq(RevisionType.DEL));
			List<RfidModuleStatus> audit = q.getResultList();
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
