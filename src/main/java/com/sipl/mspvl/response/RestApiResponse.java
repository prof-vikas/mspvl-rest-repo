package com.sipl.mspvl.response;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class RestApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;

	private int status;
	private String message;
}