package com.sipl.mspvl.dao.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.DeviceMaster;
import com.sipl.mspvl.dtos.DeviceDto;

public interface DeviceRepository extends CrudRepository<DeviceMaster, Integer> {

	@Query("select d from DeviceMaster d where d.deviceNameFromAndroid=?1 and d.isApproved=true")
	Optional<DeviceMaster> findDeviceByNameAndroid(String deviceName);

	@Query(nativeQuery = true, value = "select * from [MSPVLDB].[dbo].[device_master]")
	List<DeviceMaster> findAllDevice();

	@Query(nativeQuery = true, value = "select * from [MSPVLDB].[dbo].[device_master] d where d.[device_name_from_android]=?1 ")
	Optional<DeviceMaster> findByDeviceName(String deviceNameAndroid);

  
}
