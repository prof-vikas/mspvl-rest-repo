package com.sipl.mspvl.dao.entities;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import lombok.Data;

@Data
@Entity
@Table(name = "transaction_table")
@Audited
public class Transaction implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "barcode_id")
	private String barcode;

	@Column(name = "p_max")
	private String pMax;

	private String voc;
	private String isc;

	@Column(name = "v@p_max")
	private String voltPMax;

	@Column(name = "i@p_max")
	private String currentPMax;

	private String ff;

	@Column(name = "RSerie")
	private String rserie;

	@Column(name = "RShunt")
	private String rshunt;

	private String irradiance;

	@Column(name = "ModuleEfficiency")
	private String moduleEfficiency;

	@Column(name = "CellEfficiency")
	private String cellEfficiency;

	@Column(name = "ModTemp")
	private String modTemp;

	@Column(name = "AmbientTemp")
	private String ambientTemp;

	@Column(name = "CellArea")
	private String cellArea;

	@Column(name = "ClassDescription")
	private String classDescription;

	@Column(name = "ClassLabel")
	private String classLabel;

	@Column(name = "visual_defect_location")
	private String visualDefectLocation;

	@Column(name = "el_defect_location")
	private String elDefectLocation;

	private String remark1;
	private String remark2;

	@ManyToOne
	@JoinColumn(name = "sun_sim_id")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private SunSimulator sunSimulator;

	@ManyToOne
	@JoinColumn(name = "visual_defect_code_id")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private VisualDefectCode visualDefectCode;

	@ManyToOne
	@JoinColumn(name = "electrical_defect_code_id")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private ElectricalDefectCode electricalDefectCode;

	@ManyToOne
	@JoinColumn(name = "grade_id")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private Grade grade;

	@ManyToOne
	@JoinColumn(name = "emp_id")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private User user;

	@Column(name = "is_table_updated")
	private Boolean isTableUpdated;

	@Column(name = "creation_time")
	private LocalDateTime creationTime;

	@Column(name = "is_completed")
	private Boolean isCompleted;

	@Column(name = "is_rejected")
	private Boolean isRejected;

	@Column(name = "rejection_remark")
	private String rejectionRemark;

	@Column(name = "is_reviewed")
	private Boolean isReviewed;

	@Column(name = "review_remark")
	private String reviewRemark;

	@Column(name = "is_approved_by_admin")
	private Boolean isApprovedByAdmin;

	@Column(name = "is_rfid_set")
	private Boolean isRfidSet;

	@ManyToOne
	@JoinColumn(name = "threshold_parameter_fk")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private ThresholdParameter thresholdParameter;

	@ManyToOne
	@JoinColumn(name = "tolerance_fk")
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private Tolerance tolerance;

	@ManyToMany
	@JoinTable(name = "transaction_threshold_map", joinColumns = {
			@JoinColumn(name = "transaction_id") }, inverseJoinColumns = { @JoinColumn(name = "threshold_id") })
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private List<ThresholdParameterMasters> thresholdParameterMasters = new ArrayList<ThresholdParameterMasters>();

	@ManyToMany
	@JoinTable(name = "global_threshold_transaction_map", joinColumns = {
			@JoinColumn(name = "transaction_id_fk") }, inverseJoinColumns = {
					@JoinColumn(name = "global_threshold_fk") })
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private List<GlobalThresholdParameterMaster> globalThresholdParameterMaster = new ArrayList<GlobalThresholdParameterMaster>();

	@Column(name = "sun_sim_pk")
	private Integer sunSimPk;

	@Column(name = "Tmod_1")
	private String tMod1;

	@Column(name = "Tmod_2")
	private String tMod2;

	@Column(name = "T_Object")
	private String tObject;

	@Column(name = "T_MonCell")
	private String tMonCell;

	@Column(name = "Irr_Target")
	private String irrTarget;

	@Column(name = "T_Target")
	private String tTarget;

	private String bin;
	
	@Column(name = "is_grade_updated")
	private Boolean isGradeUpdated;
}
