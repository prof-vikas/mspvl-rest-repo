package com.sipl.mspvl.dao.entities;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.envers.Audited;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "electrical_defect_master")
@Audited
public class ElectricalDefectMaster implements Serializable {

	private static final long serialVersionUID = 5327033705235066635L;
	@Id
	private Integer id;
	
	@Column(name = "code")
	private String code;
	
	@Column(name = "defect_name")
	private String defectName;

}
