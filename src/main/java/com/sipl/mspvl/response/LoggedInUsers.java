package com.sipl.mspvl.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class LoggedInUsers {
	private String loggedInUsers;
	private String loggedInUserName;
}