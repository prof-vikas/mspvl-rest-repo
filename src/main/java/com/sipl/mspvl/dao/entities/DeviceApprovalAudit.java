package com.sipl.mspvl.dao.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
@Data
public class DeviceApprovalAudit implements Serializable {
	private static final long serialVersionUID = 1L;
//	@Column(name = "approved_by")
//	private int approvedBy;
	
	@Column(name = "approval_date")
	private LocalDate approvalDate;
}
