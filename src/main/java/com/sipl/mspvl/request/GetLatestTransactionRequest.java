package com.sipl.mspvl.request;

import lombok.Data;

@Data
public class GetLatestTransactionRequest {
	private String moduleSerialNumber;
	private String lineName;
	private String lineId;
}
