package com.sipl.mspvl.dao.entities;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.envers.Audited;

import lombok.Data;

@Data
@Entity
@Table(name = "defect_location_master")
@Audited
public class DefectLocationMaster  implements Serializable {

	private static final long serialVersionUID = -1247539295441611561L;
	@Id
	private Integer id;

	@Column(name = "cell_defect_location")
	private String cellDefectLocation; 

}
