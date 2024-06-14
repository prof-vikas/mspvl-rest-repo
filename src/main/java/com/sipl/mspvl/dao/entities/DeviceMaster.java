package com.sipl.mspvl.dao.entities;

import java.io.Serializable;
import java.time.LocalDate;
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

import lombok.Data;

@Data
@Entity
@Table(name = "device_master")
public class DeviceMaster implements Serializable {

	private static final long serialVersionUID = -1247539295441611561L;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer device_id;

	@Column(name = "device_name")
	private String deviceName;
	
	@Column(name = "device_name_from_android")
	private String deviceNameFromAndroid;

	@Column(name = "is_Approved")
	private Boolean isApproved;

	@Column(name = "Is_active")
	private Boolean isActive;

	@Column(name = "approved_by")
	private int approvedBy;
	
	@Embedded
	private DeviceApprovalAudit approvalAudit;

}
