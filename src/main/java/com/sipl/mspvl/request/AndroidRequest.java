package com.sipl.mspvl.request;

import java.util.List;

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
public class AndroidRequest {
	private String deviceId;
	private List<AndroidLogModel> requestData;
}

