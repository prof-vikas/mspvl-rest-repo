package com.sipl.mspvl.utilites;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.entities.AuditEntity;
import com.sipl.mspvl.dao.entities.SAPInterface;
import com.sipl.mspvl.dao.entities.SAPInterfaceErrorLogEntity;

@Component
public class SolarInterfaceUtil {

	public static void setAuditFields(AuditEntity auditEntity) {
		int currentUserId = 1;
		LocalDateTime now = LocalDateTime.now();
		if (auditEntity.getCreatedTime() == null) {
			auditEntity.setCreatedBy(currentUserId);
			auditEntity.setCreatedTime(now);
		}
		auditEntity.setModifiedBy(currentUserId);
		auditEntity.setModifiedTime(now);
	}

	public static void setAuditFieldsForSAP(SAPInterface sapInterface) {
		AuditEntity auditEntity = new AuditEntity();
		setAuditFields(auditEntity);
		sapInterface.setAuditEntity(auditEntity);
	}
	
	public static void setAuditFieldsForSAP(SAPInterfaceErrorLogEntity errorLogEntity) {
		AuditEntity auditEntity = new AuditEntity();
		setAuditFields(auditEntity);
		errorLogEntity.setAuditEntity(auditEntity);
	}

	public static String generateRequestId(String initials) {
		Random random = new Random();
		int number = random.nextInt(9000000) + 1000000;
		return initials + number;
	}
}
