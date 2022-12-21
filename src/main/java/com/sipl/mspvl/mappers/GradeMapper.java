package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.Grade;
import com.sipl.mspvl.dtos.GradeDto;

@Mapper(componentModel = "spring")
public interface GradeMapper {
    List<GradeDto> mapGradesToGradeDtos(List<Grade> grades);

    List<Grade> mapGradeDtosToGrade(List<GradeDto> gradeDtoToBeAdded);

//	Grade getGradeFromGradeDto(GradeDto gradeDto);

    GradeDto mapGradeToGradeDto(Grade grade);

    Grade mapGradeDtosToGrade(GradeDto gradeDtoToBeAdded);
}
