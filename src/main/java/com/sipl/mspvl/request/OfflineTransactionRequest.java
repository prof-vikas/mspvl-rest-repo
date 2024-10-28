package com.sipl.mspvl.request;

import java.time.LocalDateTime;

import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OfflineTransactionRequest {
	@NotNull(message = "Device Name is mandatory")
	private String deviceName;
	@NotNull(message = "Module Serial No is mandatory")
	private String moduleSerialNumber;
	@NotNull(message = "Module Line Id is mandatory")
	private Integer moduleLineId;
	@NotNull(message = "Module Line Name is mandatory")
	private String moduleLineName;
	@NotNull(message = "Grade Id is mandatory")
	private Integer gradeId;
	@NotNull(message = "Grade Name is mandatory")
	private String gradeName;
	@NotNull(message = "Visual Defect Id is mandatory")
	private Integer visualDefectId;
	@NotNull(message = "Visual Defect Location is mandatory")
	private String visualDefectLocation;
	@NotNull(message = "Electrical Defect Id  is mandatory")
	private Integer electricalDefectId;
	@NotNull(message = "Electrical Defect Location  is mandatory")
	private String electricalDefectLocation;
	private String remark1;
	@NotNull(message = "UserId  is mandatory")
	private Integer userId;
	@NotNull(message = "Grading Date is mandatory")
	private LocalDateTime gradingTime;
	@NotNull(message = "Unique Transaction Id is mandatory")
	private String uniqueTransactionId;
	@NotNull(message = "Default Data is mandatory")
	private int isDefaultData;
}