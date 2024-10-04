package com.sipl.mspvl.mappers;

import java.util.List;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sipl.mspvl.dao.entities.OfflineTransaction;
import com.sipl.mspvl.request.OfflineTransactionRequest;




@Mapper(componentModel = "spring")
public interface OfflineTransactionMapper {
    @Mapping(source = "moduleSerialNumber", target = "barcode")
    @Mapping(source = "moduleLineId", target = "moduleLine", ignore = true)
    @Mapping(source = "gradeId", target = "grade.id")
    @Mapping(source = "gradeName", target = "grade.name")
    @Mapping(source = "visualDefectId", target = "visualDefectCode.id")
    @Mapping(source = "visualDefectLocation", target = "visualDefectLocation")
    @Mapping(source = "electricalDefectId", target = "electricalDefectCode.id")
    @Mapping(source = "electricalDefectLocation", target = "elDefectLocation")
    @Mapping(source = "remark1", target = "remark1")
    @Mapping(source = "userId", target = "user.id")
    @Mapping(target = "isTransactionReceived", constant = "true")
    OfflineTransaction mapofflineTransactionRequestToOfflineTransaction(OfflineTransactionRequest offlineTransactionRequest);

    default List<OfflineTransaction> mapofflineTransactionRequestsToOfflineTransactions(List<OfflineTransactionRequest> offlineTransactionRequests) {
        return offlineTransactionRequests.stream()
                .map(this::mapofflineTransactionRequestToOfflineTransaction)
                .collect(Collectors.toList());
    }
}




