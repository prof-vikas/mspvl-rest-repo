package com.sipl.mspvl.dao.entities;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.envers.Audited;

import lombok.Data;

@Data
@Entity
@Table(name = "transaction_report_metadata")
@Audited
public class TransactionReportMetadata {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "user_id")
	private String userId;

	@Column(name = "barcode")
	private String barcode;

	@Column(name = "csv_file_path")
	private String filePath;

	@Column(name = "created_by")
	private String createdBy;

	@Column(name = "created_time")
	private LocalDateTime createdTime;

}
