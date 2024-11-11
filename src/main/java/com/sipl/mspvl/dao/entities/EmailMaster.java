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
import org.springframework.cache.annotation.Cacheable;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Table(name = "email_master")
@Entity
@Cacheable
@NoArgsConstructor
@Audited
public class EmailMaster implements Serializable {

	private static final long serialVersionUID = -5059108585699805353L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String name;

	@Column(name = "email_id")
	private String emailId;

	@Column(name = "creation_time")
	private LocalDateTime creationTime;

	private Boolean active;
	
	@Column(name = "created_by")
	private String createdBy;
	
	@Column(name = "modified_by")
	private String modifiedBy;
	
	@Column(name = "modified_time")
	private LocalDateTime modifiedTime;
}
