package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.TransactionReportMetadata;
import com.sipl.mspvl.dtos.TransactionReportMetadataDto;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-10-04T10:02:48+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class TransactionReportMetadataMapperImpl implements TransactionReportMetadataMapper {

    @Override
    public TransactionReportMetadataDto mapTransactionReportMetadataToTransactionReportMetadataDto(TransactionReportMetadata ransactionReportMetadata) {
        if ( ransactionReportMetadata == null ) {
            return null;
        }

        TransactionReportMetadataDto transactionReportMetadataDto = new TransactionReportMetadataDto();

        transactionReportMetadataDto.setId( ransactionReportMetadata.getId() );
        transactionReportMetadataDto.setUserId( ransactionReportMetadata.getUserId() );

        return transactionReportMetadataDto;
    }

    @Override
    public TransactionReportMetadata mapDtoToTransactionReportMetadata(TransactionReportMetadataDto transactionReportMetadataDto) {
        if ( transactionReportMetadataDto == null ) {
            return null;
        }

        TransactionReportMetadata transactionReportMetadata = new TransactionReportMetadata();

        transactionReportMetadata.setId( transactionReportMetadataDto.getId() );
        transactionReportMetadata.setUserId( transactionReportMetadataDto.getUserId() );

        return transactionReportMetadata;
    }
}
