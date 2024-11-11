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
@Table(name = "threshold_parameter")
@Entity
@Cacheable
@NoArgsConstructor
@Audited
public class ThresholdParameter implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Float voc;
    private Float isc;
    private Float ff;
    private Float rshunt;
    private Float rseries;

    @Column(name = "module_efficiency")
    private Float moduleEfficiency;

    @Column(name = "mod_temp")
    private Float modTemp;

    @Column(name = "ambient_temp")
    private Float ambientTemp;

    @Column(name = "voc_less_than_threshold")
    private Boolean vocLessThanThreshold;

    @Column(name = "isc_less_than_threshold")
    private Boolean iscLessThanThreshold;

    @Column(name = "ff_less_than_threshold")
    private Boolean ffLessThanThreshold;

    @Column(name = "rshunt_less_than_threshold")
    private Boolean rshuntLessThanThreshold;

    @Column(name = "rseries_less_than_threshold")
    private Boolean rseriesLessThanThreshold;

    @Column(name = "mod_eff_less_than_threshold")
    private Boolean modEffLessThanThreshold;

    @Column(name = "mod_temp_less_than_threshold")
    private Boolean modTempLessThanThreshold;

    @Column(name = "ambient_temp_less_than_threshold")
    private Boolean ambientTempLessThanThreshold;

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

    public ThresholdParameter(int id) {
	this.id = id;
    }
}
