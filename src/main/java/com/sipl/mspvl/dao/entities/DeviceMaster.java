package com.sipl.mspvl.dao.entities;

import java.io.Serializable;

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
@Table(name = "device_master")
@Audited
public class DeviceMaster implements Serializable {

	private static final long serialVersionUID = -1247539295441611561L;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "device_id")
	private Integer deviceId;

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

}
