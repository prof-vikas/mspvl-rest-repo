package com.sipl.mspvl.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class D {
	Metadata __metadata;
	@JsonProperty("Gernr")
	private String Gernr;
	@JsonProperty("Msg")
	private String Msg;
}
