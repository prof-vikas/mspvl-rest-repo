package com.sipl.mspvl.response;

import java.io.Serializable;
import java.util.List;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TechnologyApiResponse implements Serializable{
	private static final long serialVersionUID = 1L;
    private List<String> technology;
    private HttpStatus status;
    private String message;
    private boolean error;
}
