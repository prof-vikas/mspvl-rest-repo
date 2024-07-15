package com.sipl.mspvl.response;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class D implements Serializable{
	private static final long serialVersionUID = 1L;
	Metadata __metadata;
	@JsonProperty("Gernr")
	private String Gernr;
	@JsonProperty("Msg")
	private String Msg;
}
