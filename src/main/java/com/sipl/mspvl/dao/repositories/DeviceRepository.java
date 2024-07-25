package com.sipl.mspvl.dao.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.sipl.mspvl.dao.entities.DeviceMaster;

public interface DeviceRepository extends CrudRepository<DeviceMaster, Integer> {

	@Query("select d from DeviceMaster d where d.deviceNameFromAndroid=?1")
	Optional<DeviceMaster> findDeviceByNameAndroid(String deviceName);

	@Query(nativeQuery = true, value = "select d from DeviceMaster d where d.deviceNameFromAndroid=?1 ")
	Optional<DeviceMaster> findByDeviceName(String deviceNameAndroid);

}
