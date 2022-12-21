package com.sipl.mspvl.mappers;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.Tolerance;
import com.sipl.mspvl.dtos.ToleranceDto;

@Mapper(componentModel = "spring")
public interface ToleranceMapper {
    ToleranceDto mapToleranceToToleranceDto(Tolerance toleranceFetchedFromDb);

    Tolerance mapToleranceDtoToTolerance(ToleranceDto toleranceSavedToDb);
}
