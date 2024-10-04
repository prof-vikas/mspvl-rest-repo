package com.sipl.mspvl.request;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ModuleScanRequest {
    private Integer userId;
    private String moduleSerialNumber;
    private Integer moduleLineId;
    private String moduleLineName;
    public String RequestId;
    public Integer modeOfTransaction;
    private LocalDateTime offlineGradingTime;
}
