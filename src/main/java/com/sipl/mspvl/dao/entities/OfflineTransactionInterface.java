package com.sipl.mspvl.dao.entities;

import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.envers.Audited;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Table(name = "Offline_transaction_interface")
public class OfflineTransactionInterface {

	@Id
	@Column(name = "id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(columnDefinition = "NVARCHAR(MAX)")
	private String deviceNameFromAndroid;
	
	@Column(columnDefinition = "NVARCHAR(MAX)")
	private String requestObject;

	@Column
	private LocalDateTime responseTimestamp;
}
