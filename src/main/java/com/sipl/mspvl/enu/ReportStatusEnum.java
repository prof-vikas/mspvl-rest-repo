package com.sipl.mspvl.enu;

public enum ReportStatusEnum {
	IN_PROGRESS(1), DOWNLOAD(2), FAILED(3), NO_DATA_FOUND(4), ARCHIVE(5);

	private Integer reportStatusEnumDatatype;

	ReportStatusEnum(Integer reportStatusEnumDatatype) {
		this.reportStatusEnumDatatype = reportStatusEnumDatatype;
	}

	public Integer reportStatusEnumDatatype() {
		return reportStatusEnumDatatype;
	}

}
