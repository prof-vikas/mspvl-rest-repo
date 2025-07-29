package com.sipl.mspvl.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserDetailsShortDTO {
     private Integer id;
    private String username;
    private String email;
    private List<String> roles;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String token;
}
