package com.sipl.mspvl.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserDetailsWithMenuApiListDTO {
    private UserDetailsShortDTO user;
    private List<Object> menu;
}
