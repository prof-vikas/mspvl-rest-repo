package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.WattageTechnologyMaster;
import com.sipl.mspvl.dtos.WattageTechnologyMasterDto;

@Mapper(componentModel = "spring")
public interface WattageTechnologyMasterMapper {
    List<WattageTechnologyMasterDto> mapWattageTechnologyMasterToWattageTechnologyMasterdDto(
	    List<WattageTechnologyMaster> wattageTechnologyMaster);

    WattageTechnologyMaster mapWattageTechnologyMasterdDtoToWattageTechnologyMaster(
	    WattageTechnologyMasterDto wattageTechnologyMasterDto);

    WattageTechnologyMasterDto mapWattageTechnologyMasterToWattageTechnologyMasterDto(
	    WattageTechnologyMaster wattageTechnologyMaster);
}
