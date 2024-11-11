package com.sipl.mspvl.request;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReportRequest {
    private int moduleLineId;
    private Date fromDate;
    private Date toDate;
    private Integer modeOftransection;
}
