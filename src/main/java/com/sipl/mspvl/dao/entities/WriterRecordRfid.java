package com.sipl.mspvl.dao.entities;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.envers.Audited;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "WRITERECORD_RFID")
@NoArgsConstructor
@Audited
public class WriterRecordRfid implements Serializable {
    private static final long serialVersionUID = -8092399472924442255L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;
    @Column(name = "serial_number")
    private String serialNumber;
}
