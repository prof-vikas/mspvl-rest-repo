package com.sipl.mspvl.response;

import java.io.Serializable;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class AboutApiResponse  implements Serializable{
	private static final long serialVersionUID = 1L;
    private String about;
    private HttpStatus status;
    private String message;
    private boolean error;
}
