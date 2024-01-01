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
@Table(name = "wattage_technology_master")
@Entity
@Cacheable
@NoArgsConstructor
@Audited
public class WattageTechnologyMaster implements Serializable {
    private static final long serialVersionUID = 5076004685639789089L;
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer wattageId;
    private Integer wattage;
    private String technology;
    @Column(name = "created_by")
    private String createdBy;
    @Column(name = "created_time")
    private LocalDateTime createdTime;
}
