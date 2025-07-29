package com.sipl.mspvl.response;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class JwtTokenResponseDTO {
    private String message;
    private HttpStatus httpStatus;
    private Boolean isError;
    private UserDetailsWithMenuApiListDTO userDetailsWithMenuApiListDTO;
}

