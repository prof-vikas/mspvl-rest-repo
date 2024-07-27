package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.Transaction;
import com.sipl.mspvl.response.ModuleScanResponse;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-06-25T19:59:38+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class ModuleScanResponseMapperImpl implements ModuleScanResponseMapper {

    @Override
    public ModuleScanResponse mapTransactionToModuleScanResponse(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }

        ModuleScanResponse moduleScanResponse = new ModuleScanResponse();

        moduleScanResponse.setModuleSerialNumber( transaction.getBarcode() );
        moduleScanResponse.setRshunt( transaction.getRshunt() );
        moduleScanResponse.setRserie( transaction.getRserie() );
        moduleScanResponse.setTransactionId( transaction.getId() );
        moduleScanResponse.setPMax( transaction.getPMax() );
        moduleScanResponse.setVoc( transaction.getVoc() );
        moduleScanResponse.setIsc( transaction.getIsc() );
        moduleScanResponse.setVoltPMax( transaction.getVoltPMax() );
        moduleScanResponse.setCurrentPMax( transaction.getCurrentPMax() );
        moduleScanResponse.setFf( transaction.getFf() );
        moduleScanResponse.setIsRejected( transaction.getIsRejected() );
        moduleScanResponse.setRejectionRemark( transaction.getRejectionRemark() );
        moduleScanResponse.setClassDescription( transaction.getClassDescription() );
        moduleScanResponse.setAmbientTemp( transaction.getAmbientTemp() );
        moduleScanResponse.setModTemp( transaction.getModTemp() );
        moduleScanResponse.setModuleEfficiency( transaction.getModuleEfficiency() );
        moduleScanResponse.setClassLabel( transaction.getClassLabel() );
        moduleScanResponse.setIrradiance( transaction.getIrradiance() );

        return moduleScanResponse;
    }
}
