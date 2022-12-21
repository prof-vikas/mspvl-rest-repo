package com.sipl.mspvl.dao.repositories;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.WriterRecordRfid;

public interface WriterRecordRfidRepository extends CrudRepository<WriterRecordRfid, Integer> {
    @Query(nativeQuery = true, value = "SELECT TOP (1) TID  FROM [ModuleTrackingData_db].[dbo].[WRITERECORD_RFID] where Serial_Number =?1 and TID is not null order by Write_Time desc")
    String findTagIdBasedOnModuleSerialNumber(String serialNumber);

    @Query(nativeQuery = true, value = "SELECT count(*) FROM [ModuleTrackingData_db].[dbo].[WRITERECORD_RFID] WHERE TID = ?1")
    Integer findByTID(String tid);

    @Query(nativeQuery = true, value = "select * from [ModuleTrackingData_db].[dbo].[WRITERECORD_RFID] where Serial_Number=?1")
    WriterRecordRfid findByModuleSerialNumber(String serialNumber);
}
