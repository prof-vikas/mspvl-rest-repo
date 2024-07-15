package com.sipl.mspvl.dtos;

import java.io.Serializable;

import lombok.Data;

@Data
public class TransactionForBarcodeScanPage implements Serializable{
	private static final long serialVersionUID = 1L;
    private String moduleSerialNumber;
    private String sunSimulatorName;
    private String transactionTime;
}
