package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.VisualDefectCode;

public interface VisualDefectCodeRespository extends CrudRepository<VisualDefectCode, Integer> {
    @Query(nativeQuery = true, value = "SELECT * FROM [MSPVLDB].[dbo].[visual_defect_code_master] where active=1 order by (select SUBSTRING(code,1,2)),LEN(code),code asc")
    List<VisualDefectCode> findAll();

    @Query("select v from VisualDefectCode v where v.code=?1")
    VisualDefectCode fetchVisualDefectCodeByCodeName(String code);
}
