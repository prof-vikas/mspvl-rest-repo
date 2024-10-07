package com.sipl.mspvl.mappers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dao.entities.Grade;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dao.entities.VisualDefectCode;
import com.sipl.mspvl.dao.service.sp.model.DashboardTransaction;
import com.sipl.mspvl.dtos.TransactionDto;
import com.sipl.mspvl.dtos.TransactionReportDto;
import com.sipl.mspvl.dtos.TransactionReportMetadataDto;
import com.sipl.mspvl.models.SunSimulatorModuleTransaction;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransactionMapper {
	static String getTransactionTimeInRequiredFormat(LocalDateTime transactionTime) {
		return transactionTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
	}

	List<TransactionDto> mapDashboardTransactionsToTransactionDtos(List<DashboardTransaction> dashboardTransactionDtos);

	@Mappings({ @Mapping(target = "moduleSerialNumber", source = "barcode"),
			@Mapping(target = "transactionTime", source = "creationTime"),
			@Mapping(target = "remark", source = "remark1") })
	TransactionDto mapDashboardTransactionToTransactionDto(DashboardTransaction dashboardTransactionDto);

	@Mappings({ @Mapping(source = "id", target = "sunSimPk"), @Mapping(target = "id", ignore = true) })
	Transaction mapSunSimulatorModuleTransactionToTransaction(
			SunSimulatorModuleTransaction sunSimulatorModuleTransaction);

//TODO date formatter should come from db,no need to hardcode
	@Mappings({ @Mapping(target = "grade", source = "grade", qualifiedByName = "getGrade"),
			@Mapping(target = "remark", source = "remark1"),
			@Mapping(target = "visualDefect", source = "visualDefectCode", qualifiedByName = "getVisualDefectCode"),
			@Mapping(target = "electricalDefect", source = "electricalDefectCode", qualifiedByName = "getElectricalDefectCode"),
			@Mapping(target = "moduleSerialNumber", source = "barcode"),
			@Mapping(target = "user", source = "user.userId"),
			@Mapping(target = "transactionTime", source = "transaction.creationTime"), // dateFormat
			@Mapping(target = "sunSimulatorName", source = "sunSimulator.name"),
			@Mapping(target = "rserie", source = "transaction.rserie"),
			@Mapping(target = "rshunt", source = "transaction.rshunt"),
			@Mapping(target = "lineName", source = "transaction.sunSimulator.moduleLine.name"),
			@Mapping(target = "visualDefectLocation", source = "visualDefectLocation", qualifiedByName = "getEmptyStringIfNull"),
			@Mapping(target = "elDefectLocation", source = "elDefectLocation", qualifiedByName = "getEmptyStringIfNull") })
	TransactionDto toTransactionDto(Transaction transaction);

	@Mappings({ @Mapping(source = "grade", target = "grade.name"), @Mapping(source = "remark", target = "remark1"),
			@Mapping(source = "visualDefect", target = "visualDefectCode.code"),
			@Mapping(source = "electricalDefect", target = "electricalDefectCode.code"),
			@Mapping(source = "moduleSerialNumber", target = "barcode"),
			@Mapping(source = "user", target = "user.userId"),
			@Mapping(qualifiedByName = "getTransactionTimeInRequiredFormat", source = "transactionTime", target = "creationTime"), // dateFormat
			@Mapping(source = "sunSimulatorName", target = "sunSimulator.name") })
	Transaction mapTransactioDtoToTransaction(TransactionDto transactionDto);

	List<TransactionDto> toTransactionDtos(List<Transaction> transactions);

	static String getEmptyStringIfNull(String stringToCheck) {
		return stringToCheck == null ? "" : stringToCheck;
	}

	static String getVisualDefectCode(VisualDefectCode visualDefectCode) {
		return visualDefectCode == null ? "" : getEmptyStringIfNull(visualDefectCode.getCode());
	}

	static String getElectricalDefectCode(ElectricalDefectCode electricalDefectCode) {
		return electricalDefectCode == null ? "" : getEmptyStringIfNull(electricalDefectCode.getCode());
	}

	static String getGrade(Grade grade) {
		return grade == null ? "" : getEmptyStringIfNull(grade.getName());
	}

	default Page<TransactionDto> mapTransactionToTransactionDto(Page<Transaction> userFetchedFromDb) {
		return userFetchedFromDb.map(this::toTransactionDto);
	}

	@Mappings({ @Mapping(target = "grade", source = "grade", qualifiedByName = "getGrade"),
			@Mapping(target = "remark", source = "remark1"),
			@Mapping(target = "visualDefect", source = "visualDefectCode", qualifiedByName = "getVisualDefectCode"),
			@Mapping(target = "electricalDefect", source = "electricalDefectCode", qualifiedByName = "getElectricalDefectCode"),
			@Mapping(target = "moduleSerialNumber", source = "barcode"),
			@Mapping(target = "user", source = "user.userId"),
			@Mapping(target = "transactionTime", source = "transaction.creationTime"), // dateFormat
			@Mapping(target = "sunSimulatorName", source = "sunSimulator.name"),
			@Mapping(target = "rserie", source = "transaction.rserie"),
			@Mapping(target = "rshunt", source = "transaction.rshunt"),
			@Mapping(target = "lineName", source = "transaction.sunSimulator.moduleLine.name"),
			@Mapping(target = "visualDefectLocation", source = "visualDefectLocation", qualifiedByName = "getEmptyStringIfNull"),
			@Mapping(target = "elDefectLocation", source = "elDefectLocation", qualifiedByName = "getEmptyStringIfNull"),
	})
	TransactionReportDto mapTransactionToTransactionReportDto(Transaction transaction);

	@Mappings({ @Mapping(target = "grade", source = "grade", qualifiedByName = "getGrade"),
			@Mapping(target = "remark", source = "remark1"),
			@Mapping(target = "visualDefect", source = "visualDefectCode", qualifiedByName = "getVisualDefectCode"),
			@Mapping(target = "electricalDefect", source = "electricalDefectCode", qualifiedByName = "getElectricalDefectCode"),
			@Mapping(target = "moduleSerialNumber", source = "barcode"),
			@Mapping(target = "user", source = "user.userId"),
			@Mapping(target = "transactionTime", source = "transaction.creationTime"), // dateFormat
			@Mapping(target = "sunSimulatorName", source = "sunSimulator.name"),
			@Mapping(target = "rserie", source = "transaction.rserie"),
			@Mapping(target = "rshunt", source = "transaction.rshunt"),
			@Mapping(target = "lineName", source = "transaction.sunSimulator.moduleLine.name"),
			@Mapping(target = "visualDefectLocation", source = "visualDefectLocation", qualifiedByName = "getEmptyStringIfNull"),
			@Mapping(target = "elDefectLocation", source = "elDefectLocation", qualifiedByName = "getEmptyStringIfNull"),
			@Mapping(target = "offlineGradingTime", source = "transaction.offlineGradingTime", qualifiedByName = "getEmptyStringIfNull"), })
	TransactionReportMetadataDto mapTransactionToTransactionReportMetaDataDto(Transaction transaction);

	List<TransactionReportDto> mapTransactionsToTransactionReportDtos(List<Transaction> getGradeUpdateTransactions);

	default Page<TransactionReportMetadataDto> mapTransactionToTransactionReportMetaDataDtos(
			Page<Transaction> transactionToMap) {
		return transactionToMap.map(this::mapTransactionToTransactionReportMetaDataDto);
	}

	Transaction mapSunSimulatorModuleTransactionToTransaction(String barcode);
}
