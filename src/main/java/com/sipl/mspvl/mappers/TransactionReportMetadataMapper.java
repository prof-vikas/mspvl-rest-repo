package com.sipl.mspvl.mappers;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

import com.sipl.mspvl.dao.entities.TransactionReportMetadata;
import com.sipl.mspvl.dtos.TransactionReportMetadataDto;

@Mapper(componentModel = "spring")
public interface TransactionReportMetadataMapper {
	TransactionReportMetadataDto mapTransactionReportMetadataToTransactionReportMetadataDto(
			TransactionReportMetadata ransactionReportMetadata);

	TransactionReportMetadata mapDtoToTransactionReportMetadata(TransactionReportMetadataDto transactionReportMetadataDto);
	
//	Page<TransactionReportMetadataDto> preTransactionReportMetadataListToTransactionReportMetadataDtoList(
//			Page<TransactionReportMetadata> transactionReportMetadataList);
	
	default Page<TransactionReportMetadataDto> preTransactionReportMetadataListToTransactionReportMetadataDtoList(
			Page<TransactionReportMetadata> transactionReportMetadataList) {
		return transactionReportMetadataList.map(this::mapTransactionReportMetadataToTransactionReportMetadataDto);
	    }

}
