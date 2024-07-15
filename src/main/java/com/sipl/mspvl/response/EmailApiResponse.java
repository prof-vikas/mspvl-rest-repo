package com.sipl.mspvl.response;

import java.io.Serializable;
import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.EmailDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmailApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
	private EmailDto emailDto;
	private List<EmailDto> emailDtos;
	private HttpStatus status;
	private String message;
	private boolean error;
}