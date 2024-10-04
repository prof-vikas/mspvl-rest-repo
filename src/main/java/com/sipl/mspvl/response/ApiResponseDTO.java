package com.sipl.mspvl.response;

import java.util.List;

import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sipl.mspvl.enums.ErrorStatusCodes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponseDTO<T> {
    private T data;
    private List<T> dataList;
    private HttpStatus status;
    private String message;
    private boolean error;
    private ErrorStatusCodes errorStatusCode;
}

