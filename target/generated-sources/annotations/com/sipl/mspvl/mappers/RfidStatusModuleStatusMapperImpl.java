package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.RfidModuleStatus;
import com.sipl.mspvl.dtos.RfidStatusModuleStatusDto;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-05-31T15:47:48+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class RfidStatusModuleStatusMapperImpl implements RfidStatusModuleStatusMapper {

    @Override
    public RfidStatusModuleStatusDto mapRfidModuleStatusToRfidStatusModuleStatusDto(RfidModuleStatus rfidModuleTransaction) {
        if ( rfidModuleTransaction == null ) {
            return null;
        }

        RfidStatusModuleStatusDto rfidStatusModuleStatusDto = new RfidStatusModuleStatusDto();

        rfidStatusModuleStatusDto.setId( rfidModuleTransaction.getId() );
        rfidStatusModuleStatusDto.setRfidStatus( rfidModuleTransaction.getRfidStatus() );

        return rfidStatusModuleStatusDto;
    }

    @Override
    public RfidModuleStatus mapRfidStatusModuleStatusDtoToRfidModuleStatus(RfidStatusModuleStatusDto rfidStatusModuleStatusDto) {
        if ( rfidStatusModuleStatusDto == null ) {
            return null;
        }

        RfidModuleStatus rfidModuleStatus = new RfidModuleStatus();

        rfidModuleStatus.setId( rfidStatusModuleStatusDto.getId() );
        rfidModuleStatus.setRfidStatus( rfidStatusModuleStatusDto.getRfidStatus() );

        return rfidModuleStatus;
    }
}
