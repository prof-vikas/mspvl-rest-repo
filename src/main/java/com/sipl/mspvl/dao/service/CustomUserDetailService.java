package com.sipl.mspvl.dao.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.sipl.mspvl.dao.entities.User;
import com.sipl.mspvl.dao.repositories.UserRespository;


@Component
public class CustomUserDetailService implements UserDetailsService {

	@Autowired
	private UserRespository userRespository;

	@Override
	public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
		final Optional<User> fatchedFromDb = userRespository.findByActiveUserName(userId);
		if (fatchedFromDb.isPresent()) {
			return new org.springframework.security.core.userdetails.User(fatchedFromDb.get().getUserId(),
					fatchedFromDb.get().getPassword(), getAuthority(fatchedFromDb.get()));
		} else {
			throw new UsernameNotFoundException("User not found with username: " + userId);
		}
	}

	private Set<SimpleGrantedAuthority> getAuthority(User user) {
		Set<SimpleGrantedAuthority> authorities = new HashSet<>();
		authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()));
		return authorities;
	}

}
