package com.sipl.mspvl.dao.entities;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.envers.Audited;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "rfid_module_status")
@Audited
public class RfidModuleStatus {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "rfid_status")
	private Boolean rfidStatus;

	@Column(name = "modified_by")
	private String modifiedBy;

	@Column(name = "modified_time")
	private LocalDateTime modifiedTime;
}
