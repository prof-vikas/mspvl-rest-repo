package com.sipl.mspvl.dao.entities;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Settings {
	@Id
	@Column(name = "setting_id", nullable = false)
	private Integer settingId;

	@Column(name = "setting_key", nullable = false, unique = true)
	private String settingKey;

	@Column(name = "user_name")
	private String userName;

	@Column(name = "password")
	private String password;

	@Column(name = "url")
	private String url;
	
	@Column(name = "enabled")
	private boolean enabled;
}
