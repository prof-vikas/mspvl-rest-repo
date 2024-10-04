package com.sipl.mspvl.dao.entities;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.envers.Audited;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "global_threshold_param")
@NoArgsConstructor
@Audited
public class GlobalThresholdParameterMaster implements Serializable {
	private static final long serialVersionUID = 2219474623880268746L;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Integer Id;
	
	@Column(name = "key_element")
	private String key;
	
	private Float value;
	
	private Integer tolerance;
	
	@Column(name = "tolerance_unit")
	private String toleranceUnit;
	
	private Boolean isEnabled;
	
	@Column(name = "created_by")
	private String createdBy;
	
	@Column(name = "created_time")
	private LocalDateTime createdTime;
	
	@Column(name = "modified_by")
	private String modifiedBy;
	
	@Column(name = "modified_time")
	private LocalDateTime modifiedTime;
	
	@Column(name = "is_active")
	private Boolean isActive;
}
