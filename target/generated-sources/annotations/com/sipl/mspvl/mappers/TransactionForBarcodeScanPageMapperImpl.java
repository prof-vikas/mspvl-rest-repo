package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.SunSimulator;
import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.dtos.TransactionForBarcodeScanPage;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-06-25T19:59:37+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class TransactionForBarcodeScanPageMapperImpl implements TransactionForBarcodeScanPageMapper {

    @Override
    public List<TransactionForBarcodeScanPage> mapTransactionsToTransactionForBarcodeScanPages(List<Transaction> latestTransactionsFilteredByLineId) {
        if ( latestTransactionsFilteredByLineId == null ) {
            return null;
        }

        List<TransactionForBarcodeScanPage> list = new ArrayList<TransactionForBarcodeScanPage>( latestTransactionsFilteredByLineId.size() );
        for ( Transaction transaction : latestTransactionsFilteredByLineId ) {
            list.add( mapTransactionToTransactionForBarcodeScanPage( transaction ) );
        }

        return list;
    }

    @Override
    public TransactionForBarcodeScanPage mapTransactionToTransactionForBarcodeScanPage(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }

        TransactionForBarcodeScanPage transactionForBarcodeScanPage = new TransactionForBarcodeScanPage();

        transactionForBarcodeScanPage.setModuleSerialNumber( transaction.getBarcode() );
        transactionForBarcodeScanPage.setTransactionTime( TransactionForBarcodeScanPageMapper.getTransactionTimeInRequiredFormat( transaction.getCreationTime() ) );
        String name = transactionSunSimulatorName( transaction );
        if ( name != null ) {
            transactionForBarcodeScanPage.setSunSimulatorName( name );
        }

        return transactionForBarcodeScanPage;
    }

    private String transactionSunSimulatorName(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }
        SunSimulator sunSimulator = transaction.getSunSimulator();
        if ( sunSimulator == null ) {
            return null;
        }
        String name = sunSimulator.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }
}
