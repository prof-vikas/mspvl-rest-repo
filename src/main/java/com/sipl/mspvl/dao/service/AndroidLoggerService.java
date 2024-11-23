package com.sipl.mspvl.dao.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sipl.mspvl.dao.entities.AndroidInterface;
import com.sipl.mspvl.dao.repositories.AndroidLoggerRepository;
import com.sipl.mspvl.request.AndroidRequest;
import com.sipl.mspvl.response.AndroidRequestApiResponse;
import com.sipl.mspvl.utilites.IncomingMessageParser;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AndroidLoggerService {

	@Autowired
	private AndroidLoggerRepository androidLoggerRepository;
	
	@Autowired  
    private IncomingMessageParser incomingMessageParser;
	
	public AndroidRequestApiResponse addLog(AndroidRequest androidRequest) {
		try {
			AndroidInterface androidInterface = new AndroidInterface();
			log.info("<< start >> Android Logs <<start>>");
			log.info("Android Logs :" + androidRequest);
			log.info("<< end >> Android Logs <<end>>");
			androidInterface.setDeviceId(androidRequest.getDeviceId());
			String requestDataJson = incomingMessageParser.parseObjectToJsonString(androidRequest);
			androidInterface.setRequestData(requestDataJson);
			androidLoggerRepository.save(androidInterface);
			return new AndroidRequestApiResponse(androidRequest, null, HttpStatus.CREATED, "Android Logs Created", false);
		} catch (final Exception e) {
		log.error("Exception in while creating Android logs: ", e);
	}
		log.info("Returning error response due to exception");
		return new AndroidRequestApiResponse(null,null, HttpStatus.INTERNAL_SERVER_ERROR, "Android Logs not Created", true);
	}

}