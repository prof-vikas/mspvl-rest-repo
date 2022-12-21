package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.ElectricalDefectCode;
import com.sipl.mspvl.dtos.ElectricalDefectCodeDto;

@Mapper(componentModel = "spring")
public interface ElectricalDefectCodeMapper {
    List<ElectricalDefectCodeDto> mapElectricalDefectCodesToElectricalDefectCodeDtos(
	    List<ElectricalDefectCode> electricalDefectCodes);

    ElectricalDefectCode mapElectricalDefectCodeDtoToElectricalDefectCode(
	    ElectricalDefectCodeDto electricalDefectCodeDto);

    ElectricalDefectCodeDto mapElectricalDefectCodeToElectricalDefectCodeDto(ElectricalDefectCode electricalDefectCode);
}
