package com.sipl.mspvl.dao.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.response.CaptchaApiResponse;
import com.sipl.mspvl.utilites.CaptchaUtil;
import com.sipl.mspvl.utilites.RedisUserDetailsCacheService;

import cn.apiclub.captcha.Captcha;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CaptchaService {

	@Autowired
	private RedisUserDetailsCacheService redisUserDetailsCacheService;

	@Value("${project.name}")
	public String projectName;

	@Value("${session-validity}")
	private long cachedTagExpiryTimeout;

	public CaptchaApiResponse generateCaptcha(String userId) {
		log.info("Entering generateCaptcha method for userId: {}", userId);
		try {
			log.info("Generating captcha for userId: {}", userId);
			Captcha captcha = CaptchaUtil.createCaptcha(240, 70);
			log.info("Captcha generated with answer: {}", captcha.getAnswer());
			String uniqueCaptchaId = projectName + userId;
			String pattern = uniqueCaptchaId + "_";
			log.info("Captcha session key to delete is: {}", pattern);
			redisUserDetailsCacheService.removeCaptcha(pattern);
			if (redisUserDetailsCacheService.contains(uniqueCaptchaId + "_")) {
				return new CaptchaApiResponse(null, HttpStatus.ALREADY_REPORTED,
						"A captcha session is already in progress with user ID " + userId
								+ ". Please clear the current session and then login.",
						true);
			}
			String captchaAnswer = uniqueCaptchaId + "_" + captcha.getAnswer();
			log.info("Generated captchaAnswer key for caching: {}", captchaAnswer);
			// redisUserDetailsCacheService.putWithTimeout(captchaAnswer,captchaAnswer,
			// cachedTagExpiryTimeout );
			redisUserDetailsCacheService.putWithTimeout(captchaAnswer, captchaAnswer, cachedTagExpiryTimeout);
			log.info("Captcha answer stored in cache with key: {}", captchaAnswer);
			String encodedCaptcha = CaptchaUtil.encodeCaptcha(captcha);
			log.info("Captcha image encoded successfully");
			return new CaptchaApiResponse(encodedCaptcha, HttpStatus.OK, "Captcha image generated", false);
		} catch (final Exception e) {
			log.error("Exception in generateCaptcha: ", e);
		}
		log.info("Returning error response due to exception");
		return new CaptchaApiResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, "Captcha image not generated", true);
	}
}
