package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.VisualDefectCode;
import com.sipl.mspvl.dtos.VisualDefectCodeDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-06-15T14:51:45+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class VisualDefectCodeMapperImpl implements VisualDefectCodeMapper {

    @Override
    public List<VisualDefectCodeDto> mapVisualDefectCodesToVisualDefectCodeDtos(List<VisualDefectCode> visualDefectCodes) {
        if ( visualDefectCodes == null ) {
            return null;
        }

        List<VisualDefectCodeDto> list = new ArrayList<VisualDefectCodeDto>( visualDefectCodes.size() );
        for ( VisualDefectCode visualDefectCode : visualDefectCodes ) {
            list.add( mapVisualDefectCodeToVisualDefectCodeDto( visualDefectCode ) );
        }

        return list;
    }

    @Override
    public VisualDefectCode mapVisualDefectCodeDtoToVisualDefectCode(VisualDefectCodeDto visualDefectCodeDto) {
        if ( visualDefectCodeDto == null ) {
            return null;
        }

        VisualDefectCode visualDefectCode = new VisualDefectCode();

        visualDefectCode.setId( visualDefectCodeDto.getId() );
        visualDefectCode.setCode( visualDefectCodeDto.getCode() );
        visualDefectCode.setDescription( visualDefectCodeDto.getDescription() );

        return visualDefectCode;
    }

    @Override
    public VisualDefectCodeDto mapVisualDefectCodeToVisualDefectCodeDto(VisualDefectCode visualDefectCode) {
        if ( visualDefectCode == null ) {
            return null;
        }

        VisualDefectCodeDto visualDefectCodeDto = new VisualDefectCodeDto();

        visualDefectCodeDto.setId( visualDefectCode.getId() );
        visualDefectCodeDto.setCode( visualDefectCode.getCode() );
        visualDefectCodeDto.setDescription( visualDefectCode.getDescription() );

        return visualDefectCodeDto;
    }
}
