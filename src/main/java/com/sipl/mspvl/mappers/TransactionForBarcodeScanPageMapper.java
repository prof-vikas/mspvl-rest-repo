package com.sipl.mspvl.mappers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dtos.TransactionForBarcodeScanPage;

@Mapper(componentModel = "spring")
public interface TransactionForBarcodeScanPageMapper {
    static String getTransactionTimeInRequiredFormat(LocalDateTime transactionTime) {
	return transactionTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    List<TransactionForBarcodeScanPage> mapTransactionsToTransactionForBarcodeScanPages(
	    List<Transaction> latestTransactionsFilteredByLineId);

    @Mappings({ @Mapping(target = "moduleSerialNumber", source = "transaction.barcode"),
	    @Mapping(target = "sunSimulatorName", source = "transaction.sunSimulator.name"),
	    @Mapping(target = "transactionTime", source = "transaction.creationTime", qualifiedByName = "getTransactionTimeInRequiredFormat") })
    TransactionForBarcodeScanPage mapTransactionToTransactionForBarcodeScanPage(Transaction transaction);
}
