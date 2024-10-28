package com.sipl.mspvl.response;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Metadata implements Serializable{
	private static final long serialVersionUID = 1L;
	private String id;
	private String uri;
	private String type;
}
