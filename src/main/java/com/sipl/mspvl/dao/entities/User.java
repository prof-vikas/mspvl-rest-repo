package com.sipl.mspvl.dao.entities;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "user_master")
//@Cacheable
//@org.hibernate.annotations.Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@NoArgsConstructor
public class User implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String name;

	@Column(name = "employee_id")
	private String userId;
	private String password;

	@Column(name = "creation_time")
	private LocalDateTime creationTime;

	@ManyToOne
	@JoinColumn(name = "role_id")
	private Role role;

	private Boolean active;

	public User(int id) {
		this.id = id;
	}
	
	@Column(name = "failed_Login_Attempts")
	private Integer failedLoginAttempts;

	@Column(name = "account_Locked_Until")
	private LocalDateTime accountLockedUntil;

	@Column(name = "wrong_Password_Attempts")
	private Integer wrongPasswordAttempts;

	@Column(name = "isBlocked")
	private boolean isBlocked;

	@Column(name = "block_Time")
	private LocalDateTime blockTime;

	@Column(name = "unblock_Time")
	private LocalDateTime unblockTime;

	@Column(name = "last_Login_Time")
	private LocalDateTime lastLoginTime;

	@Column(name = "last_Logout_Time")
	private LocalDateTime lastLogoutTime;

}
