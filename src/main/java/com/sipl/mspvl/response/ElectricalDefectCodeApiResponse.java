package com.sipl.mspvl.response;

import java.io.Serializable;
import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.ElectricalDefectCodeDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ElectricalDefectCodeApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
    private ElectricalDefectCodeDto electricalDefectCodeDto;
    private List<ElectricalDefectCodeDto> electricalDefectCodeDtos;
    private HttpStatus status;
    private String message;
    private boolean error;
}
