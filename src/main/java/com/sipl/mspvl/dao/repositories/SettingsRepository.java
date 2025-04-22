package com.sipl.mspvl.dao.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.sipl.mspvl.dao.entities.Settings;

@Repository
public interface SettingsRepository extends JpaRepository<Settings, Integer> {

	@Query("SELECT s FROM Settings s WHERE s.settingKey = ?1")
	Settings findBySettingKey(String settingKey);

	@Query("SELECT s FROM Settings s WHERE s.settingKey = ?1")
	Optional<Settings> findBySettingKeyForSubmitGradingInput(String settingKey);
}