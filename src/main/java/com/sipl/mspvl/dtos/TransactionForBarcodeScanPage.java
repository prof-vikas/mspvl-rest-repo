package com.sipl.mspvl.dtos;

import lombok.Data;

@Data
public class TransactionForBarcodeScanPage {
    private String moduleSerialNumber;
    private String sunSimulatorName;
    private String transactionTime;
}
