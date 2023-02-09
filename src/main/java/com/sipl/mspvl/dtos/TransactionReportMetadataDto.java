package com.sipl.mspvl.dtos;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionReportMetadataDto {
	private Integer id;

	private String userId;

	private String filePath;

	private LocalDateTime createdTime;

}
