package com.sipl.mspvl.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.sipl.mspvl.dao.entities.EmailMaster;
import com.sipl.mspvl.dtos.EmailDto;

@Mapper(componentModel = "spring")
public interface EmailMapper {

	List<EmailDto> mapEmailToEmailDtos(List<EmailMaster> emailDetailsFetchFromDb);

	EmailDto mapEmailToEmailDto(EmailMaster activatedEmail);

	EmailMaster mapEmailDtoToEmail(EmailDto emailDto);

}
