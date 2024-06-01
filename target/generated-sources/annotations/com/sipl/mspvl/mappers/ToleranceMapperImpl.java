package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.Tolerance;
import com.sipl.mspvl.dtos.ToleranceDto;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2024-05-31T15:47:48+0530",
    comments = "version: 1.3.0.Beta2, compiler: javac, environment: Java 1.8.0_144 (Oracle Corporation)"
)
@Component
public class ToleranceMapperImpl implements ToleranceMapper {

    @Override
    public ToleranceDto mapToleranceToToleranceDto(Tolerance toleranceFetchedFromDb) {
        if ( toleranceFetchedFromDb == null ) {
            return null;
        }

        ToleranceDto toleranceDto = new ToleranceDto();

        toleranceDto.setId( toleranceFetchedFromDb.getId() );
        toleranceDto.setTolerance( toleranceFetchedFromDb.getTolerance() );
        toleranceDto.setIsActive( toleranceFetchedFromDb.getIsActive() );
        toleranceDto.setCreatedBy( toleranceFetchedFromDb.getCreatedBy() );
        toleranceDto.setCreatedTime( toleranceFetchedFromDb.getCreatedTime() );
        toleranceDto.setModifiedBy( toleranceFetchedFromDb.getModifiedBy() );
        toleranceDto.setModifiedTime( toleranceFetchedFromDb.getModifiedTime() );

        return toleranceDto;
    }

    @Override
    public Tolerance mapToleranceDtoToTolerance(ToleranceDto toleranceSavedToDb) {
        if ( toleranceSavedToDb == null ) {
            return null;
        }

        Tolerance tolerance = new Tolerance();

        tolerance.setId( toleranceSavedToDb.getId() );
        tolerance.setTolerance( toleranceSavedToDb.getTolerance() );
        tolerance.setIsActive( toleranceSavedToDb.getIsActive() );
        tolerance.setCreatedBy( toleranceSavedToDb.getCreatedBy() );
        tolerance.setCreatedTime( toleranceSavedToDb.getCreatedTime() );
        tolerance.setModifiedBy( toleranceSavedToDb.getModifiedBy() );
        tolerance.setModifiedTime( toleranceSavedToDb.getModifiedTime() );

        return tolerance;
    }
}
