package com.sipl.mspvl.dao.repositories;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;



import lombok.Data;

@Data
@Entity
@Table(name = "module_line_master")
public class ModuleLineMaster implements Serializable {

	private static final long serialVersionUID = -1321914421801725134L;

	@Id
	private Integer id;
	
	@Column(name = "name")
	private String lineName; 

}
