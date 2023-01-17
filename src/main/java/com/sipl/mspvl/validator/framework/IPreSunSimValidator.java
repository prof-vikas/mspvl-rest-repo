package com.sipl.mspvl.validator.framework;

import com.sipl.mspvl.request.ModuleScanRequest;

public interface IPreSunSimValidator {

	public String validate(ModuleScanRequest moduleScanRequest,String pmax);

}
