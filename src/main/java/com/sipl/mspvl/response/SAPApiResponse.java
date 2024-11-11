package com.sipl.mspvl.response;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SAPApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
	D d;
}
