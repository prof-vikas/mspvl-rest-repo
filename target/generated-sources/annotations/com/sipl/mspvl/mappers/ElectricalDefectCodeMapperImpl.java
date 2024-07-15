package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dtos.ElectricalDefectCodeDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-07-08T17:06:30+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class ElectricalDefectCodeMapperImpl implements ElectricalDefectCodeMapper {

    @Override
    public List<ElectricalDefectCodeDto> mapElectricalDefectCodesToElectricalDefectCodeDtos(List<ElectricalDefectCode> electricalDefectCodes) {
        if ( electricalDefectCodes == null ) {
            return null;
        }

        List<ElectricalDefectCodeDto> list = new ArrayList<ElectricalDefectCodeDto>( electricalDefectCodes.size() );
        for ( ElectricalDefectCode electricalDefectCode : electricalDefectCodes ) {
            list.add( mapElectricalDefectCodeToElectricalDefectCodeDto( electricalDefectCode ) );
        }

        return list;
    }

    @Override
    public ElectricalDefectCode mapElectricalDefectCodeDtoToElectricalDefectCode(ElectricalDefectCodeDto electricalDefectCodeDto) {
        if ( electricalDefectCodeDto == null ) {
            return null;
        }

        ElectricalDefectCode electricalDefectCode = new ElectricalDefectCode();

        electricalDefectCode.setId( electricalDefectCodeDto.getId() );
        electricalDefectCode.setCode( electricalDefectCodeDto.getCode() );
        electricalDefectCode.setDescription( electricalDefectCodeDto.getDescription() );

        return electricalDefectCode;
    }

    @Override
    public ElectricalDefectCodeDto mapElectricalDefectCodeToElectricalDefectCodeDto(ElectricalDefectCode electricalDefectCode) {
        if ( electricalDefectCode == null ) {
            return null;
        }

        ElectricalDefectCodeDto electricalDefectCodeDto = new ElectricalDefectCodeDto();

        electricalDefectCodeDto.setId( electricalDefectCode.getId() );
        electricalDefectCodeDto.setCode( electricalDefectCode.getCode() );
        electricalDefectCodeDto.setDescription( electricalDefectCode.getDescription() );

        return electricalDefectCodeDto;
    }
}
