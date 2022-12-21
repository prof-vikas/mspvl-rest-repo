package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.VisualDefectCode;
import com.sipl.mspvl.dtos.VisualDefectCodeDto;

@Mapper(componentModel = "spring")
public interface VisualDefectCodeMapper {
    List<VisualDefectCodeDto> mapVisualDefectCodesToVisualDefectCodeDtos(List<VisualDefectCode> visualDefectCodes);

    VisualDefectCode mapVisualDefectCodeDtoToVisualDefectCode(VisualDefectCodeDto visualDefectCodeDto);

    VisualDefectCodeDto mapVisualDefectCodeToVisualDefectCodeDto(VisualDefectCode visualDefectCode);
}
