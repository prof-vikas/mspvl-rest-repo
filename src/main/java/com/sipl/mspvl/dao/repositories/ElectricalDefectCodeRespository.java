package com.sipl.mspvl.dao.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.ElectricalDefectCode;

public interface ElectricalDefectCodeRespository extends CrudRepository<ElectricalDefectCode, Integer> {

    @Query(nativeQuery = true, value = "SELECT * FROM [MSPVLDB].[dbo].[electrical_defect_code_master] where active=1 order by (select SUBSTRING(code,1,2)),LEN(code),code asc")
    List<ElectricalDefectCode> findAll();

    @Query("select e from ElectricalDefectCode e where e.code=?1")
    ElectricalDefectCode findElectricalDefectByCode(String code);
}
