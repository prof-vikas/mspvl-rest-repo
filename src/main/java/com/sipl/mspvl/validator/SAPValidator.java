package com.sipl.mspvl.validator;

import java.util.Optional;

import com.sipl.mspvl.models.SunSimulatorModuleTransaction;
import com.sipl.mspvl.request.ModuleScanRequest;
import com.sipl.mspvl.response.ModuleScanApiResponse;

public interface SAPValidator {
	public Optional<ModuleScanApiResponse> validateSAPDetails(SunSimulatorModuleTransaction sunSimulatorModuleTransaction, ModuleScanRequest moduleScanRequest);
}
