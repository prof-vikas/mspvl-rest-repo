package com.sipl.mspvl.models;

import lombok.Data;

@Data
public class RfidModuleTransaction {
    private Integer primaryId;
    private String serialNumber;
    private String tId;
    private String comment;
    private String writeStatus;
    private String dateTime;
    private String pMax;
}
