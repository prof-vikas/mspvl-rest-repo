package com.sipl.mspvl.dao.entities;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "sun_simulator_master")
//@org.hibernate.annotations.Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
//@Cacheable
@NoArgsConstructor
@Audited
public class SunSimulator implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Integer id;

	@Column(name = "sun_simulator_name")
	private String name;

	@Column(name = "server_name")
	private String serverName;

	@ManyToOne
	@JoinColumn(name = "module_line_id")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private ModuleLine moduleLine;

	@Column(name = "Is_Sun_Sim_Online")
	private boolean isSunSimulatorOnline;

	@Column(name = "careation_time")
	private Date creationTime;

	public SunSimulator(int id) {
		this.id = id;
	}
}
