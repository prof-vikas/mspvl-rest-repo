package com.sipl.mspvl.dao.service;

public interface UserDetailsCacheService {
	void put(String key, String value, long ttl);
    String get(String key);
    void remove(String key);
    boolean contains(String key);
}