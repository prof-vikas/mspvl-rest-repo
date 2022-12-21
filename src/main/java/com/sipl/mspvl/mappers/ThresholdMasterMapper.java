package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import com.sipl.mspvl.dao.entities.ThresholdParameterMasters;
import com.sipl.mspvl.dtos.ThresholdMasterDto;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ThresholdMasterMapper {
    ThresholdMasterMapper INSTANCE = Mappers.getMapper(ThresholdMasterMapper.class);

    @Mappings({
	    @Mapping(target = "wattageId", source = "thresholdParameterFetchedFromDb.wattageTechnologyMaster.wattageId"),
	    @Mapping(target = "wattage", source = "thresholdParameterFetchedFromDb.wattageTechnologyMaster.wattage"),
	    @Mapping(target = "technology", source = "thresholdParameterFetchedFromDb.wattageTechnologyMaster.technology") })
    ThresholdMasterDto mapThresholdParameterMastersToThresholdMasterDto(
	    ThresholdParameterMasters thresholdParameterFetchedFromDb);

    @Mappings({ @Mapping(target = "wattageTechnologyMaster.wattageId", source = "wattageId"),
	    @Mapping(target = "wattageTechnologyMaster.wattage", source = "wattage"),
	    @Mapping(target = "wattageTechnologyMaster.technology", source = "technology") })
    ThresholdParameterMasters mapThresholdMasterDtoToThresholdParameterMasters(
	    ThresholdMasterDto thresholdParameterFetchedFromUI);

    List<ThresholdParameterMasters> mapThresholdMasterDtoToThresholdParameterMasters(
	    List<ThresholdMasterDto> thresholdParameterFetchedFromUI);

    List<ThresholdMasterDto> mapThresholdParameterMastersToThresholdMasterDto(
	    List<ThresholdParameterMasters> thresholdParameterSavedToDb);

    List<ThresholdMasterDto> mapThresholdParameterToThresholdMasterDto(
	    Iterable<ThresholdParameterMasters> thresholdParameterSavedToDb);
}
//@Mapping(target="isActive" , source="thresholdParameterFetchedFromDb.isActive")
//@Mapping(target="isActive" , source="thresholdParameterFetchedFromUI.isActive")