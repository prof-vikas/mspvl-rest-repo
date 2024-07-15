package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.ModuleLine;
import com.sipl.mspvl.dtos.ModuleLineDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-07-05T11:16:34+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class ModuleLineMapperImpl implements ModuleLineMapper {

    @Override
    public List<ModuleLineDto> mapModuleLinesToModuleLineDtos(List<ModuleLine> moduleLines) {
        if ( moduleLines == null ) {
            return null;
        }

        List<ModuleLineDto> list = new ArrayList<ModuleLineDto>( moduleLines.size() );
        for ( ModuleLine moduleLine : moduleLines ) {
            list.add( mapModuleLineToModuleLineDto( moduleLine ) );
        }

        return list;
    }

    @Override
    public ModuleLineDto mapModuleLineToModuleLineDto(ModuleLine moduleLine) {
        if ( moduleLine == null ) {
            return null;
        }

        ModuleLineDto moduleLineDto = new ModuleLineDto();

        moduleLineDto.setModuleLineId( moduleLine.getId() );
        moduleLineDto.setModuleLineName( moduleLine.getName() );

        return moduleLineDto;
    }
}
