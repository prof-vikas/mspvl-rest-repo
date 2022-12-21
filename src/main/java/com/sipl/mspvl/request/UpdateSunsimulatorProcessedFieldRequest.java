package com.sipl.mspvl.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateSunsimulatorProcessedFieldRequest {
    private Integer sunSimPK;
    private Integer valueToSet;
    private String servername;
    private String dbName;
}
