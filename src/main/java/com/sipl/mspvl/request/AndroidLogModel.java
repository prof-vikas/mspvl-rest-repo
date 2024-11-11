package com.sipl.mspvl.request;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AndroidLogModel {
	private String errorLocation;
	private String errorLogs;
	private LocalDateTime errorTime;
	private boolean isError;
}

