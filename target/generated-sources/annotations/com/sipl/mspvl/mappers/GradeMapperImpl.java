package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.Grade;
import com.sipl.mspvl.dtos.GradeDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-06-15T14:51:44+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class GradeMapperImpl implements GradeMapper {

    @Override
    public List<GradeDto> mapGradesToGradeDtos(List<Grade> grades) {
        if ( grades == null ) {
            return null;
        }

        List<GradeDto> list = new ArrayList<GradeDto>( grades.size() );
        for ( Grade grade : grades ) {
            list.add( mapGradeToGradeDto( grade ) );
        }

        return list;
    }

    @Override
    public List<Grade> mapGradeDtosToGrade(List<GradeDto> gradeDtoToBeAdded) {
        if ( gradeDtoToBeAdded == null ) {
            return null;
        }

        List<Grade> list = new ArrayList<Grade>( gradeDtoToBeAdded.size() );
        for ( GradeDto gradeDto : gradeDtoToBeAdded ) {
            list.add( mapGradeDtosToGrade( gradeDto ) );
        }

        return list;
    }

    @Override
    public GradeDto mapGradeToGradeDto(Grade grade) {
        if ( grade == null ) {
            return null;
        }

        GradeDto gradeDto = new GradeDto();

        gradeDto.setId( grade.getId() );
        gradeDto.setName( grade.getName() );
        gradeDto.setDescription( grade.getDescription() );
        gradeDto.setActive( grade.getActive() );

        return gradeDto;
    }

    @Override
    public Grade mapGradeDtosToGrade(GradeDto gradeDtoToBeAdded) {
        if ( gradeDtoToBeAdded == null ) {
            return null;
        }

        Grade grade = new Grade();

        grade.setId( gradeDtoToBeAdded.getId() );
        grade.setName( gradeDtoToBeAdded.getName() );
        grade.setDescription( gradeDtoToBeAdded.getDescription() );
        grade.setActive( gradeDtoToBeAdded.getActive() );

        return grade;
    }
}
