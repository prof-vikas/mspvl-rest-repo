package com.sipl.mspvl.response;

import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.ElectricalDefectCodeDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ElectricalDefectCodeApiResponse {
    private ElectricalDefectCodeDto electricalDefectCodeDto;
    private List<ElectricalDefectCodeDto> electricalDefectCodeDtos;
    private HttpStatus status;
    private String message;
    private boolean error;
}
