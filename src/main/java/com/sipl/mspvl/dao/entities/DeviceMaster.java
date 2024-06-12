package com.sipl.mspvl.dao.entities;

import java.io.Serializable;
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
	private Integer id;

	@Column(name = "device_name_android", unique = true)
	private String deviceNameAndroid;

	@Column(name = "last_Login_Time")
	private LocalDateTime lastLoginTime;

	@Column(name = "is_Approved")
	private Boolean isApproved;
	

//	@Embedded
//	private AuditEntity auditEntity;

//	public void setUser(String userId) {
//		// TODO Auto-generated method stub
//		
//	}


}
