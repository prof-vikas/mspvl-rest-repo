package com.sipl.mspvl.dao.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;



import lombok.Data;

@Data
@Entity
@Table(name = "transaction_report_metadata")
public class TransactionReportMetadata {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(name = "user_id")
	private String userId;
	
	@Column(name = "barcode")
	private String barcode;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(name = "line_id")
	private String lineId;

	@Column(name = "line_side")
	private String lineSideId;

	@Column(name = "shift_id")
	private String shiftId;

	@Column(name = "csv_file_path")
	private String filePath;

	@Column(name = "status")
	private int status;

	@Column(name = "created_by")
	private String createdBy;

	@Column(name = "created_time")
	private LocalDateTime createdTime;
	
	@Column(name = "modified_time")
	private LocalDateTime modifiedTime;
	
	@Column(name = "modified_by")
	private String modifiedBy;


}
