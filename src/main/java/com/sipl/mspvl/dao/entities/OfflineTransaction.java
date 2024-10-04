package com.sipl.mspvl.dao.entities;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "offline_transaction")
public class OfflineTransaction  {


	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "offline_trans_id")
	private Long offlineTransactionId;

	@Column(name = "barcode_id")
	private String barcode;

	@ManyToOne
	@JoinColumn(name = "visual_defect_code_id")
	private VisualDefectCode visualDefectCode;
	
	@Column(name = "visual_defect_location")
	private String visualDefectLocation;
	
	@ManyToOne
	@JoinColumn(name = "electrical_defect_code_id")
	private ElectricalDefectCode electricalDefectCode;
	
	@Column(name = "el_defect_location")
	private String elDefectLocation;

	private String remark1;

	@ManyToOne
	@JoinColumn(name = "module_line_id")
	private ModuleLine moduleLine;

	@ManyToOne
	@JoinColumn(name = "grade_id")
	private Grade grade;

	@ManyToOne
	@JoinColumn(name = "emp_id")
	private User user;
	
	@Column(name = "is_transaction_received")
	private Boolean isTransactionReceived;
	
	@Column(name = "grading_time")
	private LocalDateTime gradingTime;
	
	@Column(name = "is_processed")
	private Boolean isProcessed;
	
	@Column(name = "is_default_data")
	private int isDefaultData;
	
	@Embedded
	private AuditEntity auditEntity;
}


