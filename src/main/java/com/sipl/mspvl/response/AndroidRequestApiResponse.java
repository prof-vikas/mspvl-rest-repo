package com.sipl.mspvl.response;

import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.request.AndroidRequest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class AndroidRequestApiResponse {
	private AndroidRequest androidLogModel;
	private List<AndroidRequest> androidLogModels;
	private HttpStatus status;
	private String message;
	private boolean error;
}
