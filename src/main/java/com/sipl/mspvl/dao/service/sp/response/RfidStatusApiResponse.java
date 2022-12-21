package com.sipl.mspvl.dao.service.sp.response;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dtos.RfidStatusModuleStatusDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RfidStatusApiResponse {
    private RfidStatusModuleStatusDto rfidStatusModuleStatusDto;
    private HttpStatus status;
    private String message;
    private boolean error;
}
