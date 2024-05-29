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
@Entity
@Table(name = "electrical_defect_code_master")
@Cacheable
//@org.hibernate.annotations.Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@NoArgsConstructor
@Audited
public class ElectricalDefectCode implements Serializable {
	private static final long serialVersionUID = 1L;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "code")
	private String code;

	@Column(name = "description")
	private String description;

	@Column(name = "creation_time")
	private LocalDateTime creationTime;

	private Boolean active;

	public ElectricalDefectCode(int id) {
		this.id = id;
	}
}
