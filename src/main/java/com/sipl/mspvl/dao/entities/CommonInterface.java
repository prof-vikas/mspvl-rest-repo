package com.sipl.mspvl.dao.entities;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import com.sipl.mspvl.enums.RequestStatus;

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
@Table(name = "common_interface")
public class CommonInterface {

	@Id
	@Column(name = "id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column
	private String requestId;

	@Column(columnDefinition = "NVARCHAR(MAX)")
	private String requestObject;

	@Column(nullable = false, updatable = false)
	private LocalDateTime requestTimestamp = LocalDateTime.now();

	@Column(columnDefinition = "NVARCHAR(MAX)")
	private String responseObject;

	@Column
	private LocalDateTime responseTimestamp;

	@Enumerated(EnumType.STRING)
	private RequestStatus status;

	@Column(name = "error_log_ids")
	private String errorLogEntityIds;

	@Column
	private boolean isActive = true;

	@Column
	private short retryCount = 0;

	@Column
	private short maxRetryCount = 30;

	@Column(columnDefinition = "NVARCHAR(500)")
	private String requestUrl;

	@Column
	private boolean authRequired = false;

	@ManyToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "user_id")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private User user;

	@Column
	private String className;

	public void setErrorLogEntityIds(List<ErrorLogEntity> errorLogEntities) {
		this.errorLogEntityIds = errorLogEntities.stream().map(errorLogEntity -> errorLogEntity.getId().toString())
				.collect(Collectors.joining(","));
	}

	@Column(name = "barcode")
	private String barcode;

	@Column(name = "isPosted")
	private Boolean isPosted;

	@ManyToOne
	@JoinColumn(name = "request_type_id")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private RequestType requestType;

	@Embedded
	private AuditEntity auditEntity;

}
