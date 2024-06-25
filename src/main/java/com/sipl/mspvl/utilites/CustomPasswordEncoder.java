package com.sipl.mspvl.utilites;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CustomPasswordEncoder implements PasswordEncoder {

	@Autowired
	private EncryptionDecryptionUtil encryptionDecryptionUtil;

	@Override
	public String encode(CharSequence rawPassword) {
		return encryptionDecryptionUtil.encryptMsg(rawPassword.toString());
	}

	@Override
	public boolean matches(CharSequence rawPassword, String encodedPassword) {
		log.info("Received password is ->{}", rawPassword.toString());
		log.info("Encoded existing password is ->{}", encodedPassword);
		String newEncodedPassword = encryptionDecryptionUtil.encryptMsg(rawPassword.toString());
		log.info("New encode password is ->{}", newEncodedPassword);
		return newEncodedPassword.equals(encodedPassword);
	}
}

