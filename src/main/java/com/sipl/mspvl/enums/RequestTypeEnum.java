package com.sipl.mspvl.enums;

public enum RequestTypeEnum {

	SUN_SIMULATOR_API_CALL(1), SAP_HU_API_CALL(2), SAP_FINAL_GRADING_API_CALL(3);

	private int requestTypeId;

	private RequestTypeEnum requestType;

	RequestTypeEnum(int requestTypeId) {
		this.requestTypeId = requestTypeId;
	}

	public int getRequestTypeId() {
		return requestTypeId;
	}

	public RequestTypeEnum getStatus() {
		return requestType;
	}
}
