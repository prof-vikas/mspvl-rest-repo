package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.TransactionReportMetadata;
import com.sipl.mspvl.dtos.TransactionReportMetadataDto;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2023-02-09T15:34:47+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 11.0.14 (Oracle Corporation)"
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
        transactionReportMetadataDto.setFilePath( ransactionReportMetadata.getFilePath() );
        transactionReportMetadataDto.setCreatedTime( ransactionReportMetadata.getCreatedTime() );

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
        transactionReportMetadata.setFilePath( transactionReportMetadataDto.getFilePath() );
        transactionReportMetadata.setCreatedTime( transactionReportMetadataDto.getCreatedTime() );

        return transactionReportMetadata;
    }
}
