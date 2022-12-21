package com.sipl.mspvl.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmailDetailsRequest {
	private String fromEmail;
	private String toEmail;
	private String subject;
	private String body;
}

