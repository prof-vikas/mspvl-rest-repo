package com.sipl.mspvl.mappers;

import com.sipl.mspvl.dao.entities.EmailMaster;
import com.sipl.mspvl.dtos.EmailDto;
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
public class EmailMapperImpl implements EmailMapper {

    @Override
    public List<EmailDto> mapEmailToEmailDtos(List<EmailMaster> emailDetailsFetchFromDb) {
        if ( emailDetailsFetchFromDb == null ) {
            return null;
        }

        List<EmailDto> list = new ArrayList<EmailDto>( emailDetailsFetchFromDb.size() );
        for ( EmailMaster emailMaster : emailDetailsFetchFromDb ) {
            list.add( mapEmailToEmailDto( emailMaster ) );
        }

        return list;
    }

    @Override
    public EmailDto mapEmailToEmailDto(EmailMaster activatedEmail) {
        if ( activatedEmail == null ) {
            return null;
        }

        EmailDto emailDto = new EmailDto();

        emailDto.setId( activatedEmail.getId() );
        emailDto.setName( activatedEmail.getName() );
        emailDto.setEmailId( activatedEmail.getEmailId() );
        emailDto.setActive( activatedEmail.getActive() );
        emailDto.setCreationTime( activatedEmail.getCreationTime() );
        emailDto.setCreatedBy( activatedEmail.getCreatedBy() );
        emailDto.setModifiedBy( activatedEmail.getModifiedBy() );
        emailDto.setModifiedTime( activatedEmail.getModifiedTime() );

        return emailDto;
    }

    @Override
    public EmailMaster mapEmailDtoToEmail(EmailDto emailDto) {
        if ( emailDto == null ) {
            return null;
        }

        EmailMaster emailMaster = new EmailMaster();

        emailMaster.setId( emailDto.getId() );
        emailMaster.setName( emailDto.getName() );
        emailMaster.setEmailId( emailDto.getEmailId() );
        emailMaster.setCreationTime( emailDto.getCreationTime() );
        emailMaster.setActive( emailDto.getActive() );
        emailMaster.setCreatedBy( emailDto.getCreatedBy() );
        emailMaster.setModifiedBy( emailDto.getModifiedBy() );
        emailMaster.setModifiedTime( emailDto.getModifiedTime() );

        return emailMaster;
    }
}
