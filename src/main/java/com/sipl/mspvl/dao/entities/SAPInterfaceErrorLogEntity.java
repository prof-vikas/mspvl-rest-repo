//package com.sipl.mspvl.dao.entities;
//
//import java.time.LocalDateTime;
//
//import javax.persistence.Column;
//import javax.persistence.Embedded;
//import javax.persistence.Entity;
//import javax.persistence.EnumType;
//import javax.persistence.Enumerated;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
//import javax.persistence.Id;
//import javax.persistence.Table;
//
//import com.sipl.mspvl.enums.ErrorStatusCodes;
//
//import lombok.AllArgsConstructor;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//import lombok.ToString;
//
//@Getter
//@Setter
//@ToString
//@Entity
//@AllArgsConstructor
//@NoArgsConstructor
//@Table(name = "sap_interface_error_logs")
//public class SAPInterfaceErrorLogEntity {
//
//	@Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(name = "error_id")
//    private Long id;
//
//    @Column(length = 50)
//    private String requestId;
//
//    @Column(columnDefinition = "TEXT")
//    private String stackTrace;
//
//    @Column(columnDefinition = "TEXT")
//    private String message;
//
//    @Enumerated(EnumType.STRING)
//    @Column(length = 50)
//    private ErrorStatusCodes errorStatusCode;
//
//    @Column
//    private LocalDateTime timestamp = LocalDateTime.now();
//    
//    @Column(length = 50)
//    private String className;
//    
//    @Embedded
//    private AuditEntity auditEntity;
//}
//
