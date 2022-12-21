package com.sipl.mspvl.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.response.ModuleScanResponse;

@Mapper(componentModel = "spring")
public interface ModuleScanResponseMapper {
    @Mappings({ @Mapping(target = "transactionId", source = "transaction.id"),
	    @Mapping(target = "moduleSerialNumber", source = "transaction.barcode"),
	    @Mapping(target = "rserie", source = "transaction.rserie"),
	    @Mapping(target = "rshunt", source = "transaction.rshunt") })
    ModuleScanResponse mapTransactionToModuleScanResponse(Transaction transaction);
}
