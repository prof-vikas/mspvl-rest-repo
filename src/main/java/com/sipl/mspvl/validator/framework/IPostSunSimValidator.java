package com.sipl.mspvl.validator.framework;

import com.sipl.mspvl.dao.entities.Transaction;

public interface IPostSunSimValidator {
	public String validate(Transaction transaction);
}
