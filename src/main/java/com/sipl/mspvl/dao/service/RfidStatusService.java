package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.RfidModuleStatus;
import com.sipl.mspvl.dao.repositories.RfidModuleStatusRepository;
import com.sipl.mspvl.dao.service.sp.response.RfidStatusApiResponse;
import com.sipl.mspvl.dtos.RfidStatusModuleStatusDto;
import com.sipl.mspvl.mappers.RfidStatusModuleStatusMapper;

import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RfidStatusService {

	@Autowired
	private RfidModuleStatusRepository rfidStatusModuleStatusRepository;

	@Autowired
	private RfidStatusModuleStatusMapper rfidStatusModuleStatusMapper;

	@Cacheable(value = "getRfidStatus")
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

	@Synchronized
	@CacheEvict(value = { "getRfidStatus" }, allEntries = true)
	public RfidStatusApiResponse updateRfidStatus(RfidStatusModuleStatusDto rfidStatusModuleStatusDto) {
		log.info("<<start>>updateRfidStatus<<start>>");
		try {
			Optional<RfidModuleStatus> rfidModuleTransaction = rfidStatusModuleStatusRepository
					.getRfidStatusBasedOnId(rfidStatusModuleStatusDto.getId());
			if (rfidModuleTransaction.isPresent()) {
				RfidModuleStatus rfidModuleStatusToUpdate = rfidModuleTransaction.get();
				log.info("Rfid Status is--> " + rfidModuleStatusToUpdate.getRfidStatus());
				rfidModuleStatusToUpdate.setRfidStatus(rfidStatusModuleStatusDto.getRfidStatus());
				rfidModuleStatusToUpdate.setModifiedBy(rfidStatusModuleStatusDto.getModifiedBy());
				rfidModuleStatusToUpdate.setModifiedTime(LocalDateTime.now());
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
}
