package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import com.sipl.mspvl.dao.entities.ModuleLine;
import com.sipl.mspvl.dtos.ModuleLineDto;

@Mapper(componentModel = "spring")
public interface ModuleLineMapper {
    List<ModuleLineDto> mapModuleLinesToModuleLineDtos(List<ModuleLine> moduleLines);

    @Mappings({ @Mapping(target = "moduleLineId", source = "moduleLine.id"),
	    @Mapping(target = "moduleLineName", source = "moduleLine.name") })
    ModuleLineDto mapModuleLineToModuleLineDto(ModuleLine moduleLine);
}
