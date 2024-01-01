package com.sipl.mspvl.dao.entities;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.envers.Audited;
import org.springframework.cache.annotation.Cacheable;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Table(name = "Threshold_parameters_master")
@Entity
@Cacheable
@NoArgsConstructor
@Audited
public class ThresholdParameterMasters implements Serializable {
    private static final long serialVersionUID = -8793530766920928835L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer Id;
    @Column(name = "key_element")
    private String keyElement;
    private Float value;
    private Boolean isEnabled;
    @ManyToOne
    @JoinColumn(name = "wattage_id")
    private WattageTechnologyMaster wattageTechnologyMaster;
    /*
     * @Column(name = "is_less_than_threshold") private Boolean isLessThanThreshold;
     */
    @Column(name = "is_deleted")
    private Boolean isDeleted;
    @Column(name = "created_by")
    private String createdBy;
    @Column(name = "created_time")
    private LocalDateTime createdTime;
    @Column(name = "modified_by")
    private String modifiedBy;
    @Column(name = "modified_time")
    private LocalDateTime modifiedTime;
    @Column(name = "is_active")
    private Boolean isActive;
//    @ManyToMany(mappedBy = "thresholdParameterMasters")
//    private List<Transaction> transactions = new ArrayList<Transaction>();
}
