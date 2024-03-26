package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dtos.TransactionReportDto;






@Mapper(componentModel = "spring")

public interface ModuleTransactionReportMapper {
	
	/*
	 * List<TransactionReportDto>
	 * preELModuleTransactionListToPreELModuleTransactionDtoList( List<Transaction>
	 * preELModuleTransactionList);
	 * 
	 * 
	 * @Mappings({ @Mapping(target = "moduleLineMaster", source =
	 * "moduleLineMaster.lineName"),
	 * 
	 * @Mapping(target = "sideMaster", source = "sideMaster.blockName"),
	 * 
	 * @Mapping(target = "shiftMaster", source = "shiftMaster.shiftName") ,
	 * 
	 * @Mapping(target = "electricalDefectMaster", source =
	 * "electricalDefectMaster.code") ,
	 * 
	 * @Mapping(target = "visualDefectMaster", source = "visualDefectMaster.code") ,
	 * 
	 * @Mapping(target = "defectLocationMaster", source =
	 * "defectLocationMaster.cellDefectLocation") ,
	 * 
	 * @Mapping(target = "stringerMaster", source = "stringerMaster.stringerName"),
	 * 
	 * @Mapping(target = "poorBussingMaster", source = "poorBussingMaster.code"),
	 * 
	 * @Mapping(target = "locationPoorBussing", source =
	 * "locationPoorBussing.cellDefectLocation")})
	 * 
	 * TransactionReportDto preELModuleTransactionToPreELModuleTransactionDto(
	 * Transaction preELModuleTransactionList);
	 */

}
