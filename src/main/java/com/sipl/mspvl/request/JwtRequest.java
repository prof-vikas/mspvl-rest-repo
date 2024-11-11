package com.sipl.mspvl.request;


import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtRequest {
	private String userName;
	private String password;
	private String captchaValue;
	private String deviceNameFromAndroid;
	private LocalDateTime lastActivityTime;
	private LocalDateTime cacheExpirationTime;
	private Boolean isHht;
}