package com.sipl.mspvl.dao.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.CommonInterface;
import com.sipl.mspvl.dao.entities.SAPStatus;
import com.sipl.mspvl.dao.repositories.CommonInterfaceRepository;
import com.sipl.mspvl.dao.repositories.SapStatusRepository;
import com.sipl.mspvl.dtos.SAPStatusDto;
import com.sipl.mspvl.mappers.SapStatusMapper;
import com.sipl.mspvl.response.SAPStatusApiResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SapStatusService {
	@Autowired
	SapStatusRepository sapStatusRepository;
	@Autowired
	SapStatusMapper sapStatusMapper;
	@Autowired
	private CommonInterfaceRepository commonInterfaceRepository;

	public SAPStatusApiResponse updateSapStatus(SAPStatusDto sapStatusDto) {
		log.info("<<start>>updateRfidStatus<<start>>");
		try {
			Optional<SAPStatus> sapTransaction = sapStatusRepository.getSapStatusBasedOnId(sapStatusDto.getId());
			if (sapTransaction.isPresent()) {
				SAPStatus sapStatusToUpdate = sapTransaction.get();
				sapStatusToUpdate.setSapStatus(sapStatusDto.getSapStatus());
				sapStatusToUpdate.setModifiedBy(sapStatusDto.getModifiedBy());
				sapStatusToUpdate.setModifiedTime(LocalDateTime.now());
				log.info("Sap status is " + sapStatusToUpdate.getSapStatus() + " and updated by "
						+ sapStatusToUpdate.getModifiedBy() + " on " + sapStatusToUpdate.getModifiedTime());
				SAPStatus sapStausUpdated = sapStatusRepository.save(sapStatusToUpdate);
				return new SAPStatusApiResponse(sapStatusMapper.mapSapStatusToSapStatusDto(sapStausUpdated),
						HttpStatus.OK, "SAP  Status Updated Successfully", false);
			} else {
				return new SAPStatusApiResponse(null, HttpStatus.NOT_MODIFIED, "SAP Status Not Updated Successfully",
						true);
			}
		} catch (Exception e) {
			log.error("Exception in updateSAPStatus: ", e);
		}
		log.info("<<end>>updateRfidStatus<<end>>");
		return new SAPStatusApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", true);
	}

	public SAPStatusApiResponse getRfidStatus() {
		log.info("<<start>>getSapdStatus<<start>>");
		try {
			final SAPStatus SapTransaction = sapStatusRepository.getSapStatusDetails();
			if (SapTransaction != null) {
				return new SAPStatusApiResponse(sapStatusMapper.mapSapStatusToSapStatusDto(SapTransaction),
						HttpStatus.FOUND, "Sap  Status Found", false);
			} else {
				return new SAPStatusApiResponse(null, HttpStatus.NOT_FOUND, "Sap Status Not Found", true);
			}
		} catch (Exception e) {
			log.error("Exception in getRfidStatus: ", e);
		}
		log.info("<<end>>getSapStatus<<end>>");
		return new SAPStatusApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", true);
	}

	public Page<CommonInterface> searchSAPInterfaces(String barcode, LocalDateTime startDateTime,
			LocalDateTime endDateTime, int page, Integer requestTypeId, int size) {
		log.info(
				"Searching CommonInterface records with parameters - barcode: {}, startDate: {}, endDate: {}, page: {}, requestTypeId: {}, size: {}",
				barcode, startDateTime, endDateTime, page, requestTypeId, size);

		Pageable pageable = PageRequest.of(page, size);

		Page<CommonInterface> result = commonInterfaceRepository.searchSAPInterfaces(barcode, startDateTime,
				endDateTime, requestTypeId, pageable);

		log.info("Found {} records matching the search criteria.", result.getTotalElements());

		return result;
	}
}
