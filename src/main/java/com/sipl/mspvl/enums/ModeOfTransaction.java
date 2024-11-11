package com.sipl.mspvl.enums;

public enum ModeOfTransaction {
	OFFLINE(1), ONLINE(2);

	private final int modeOfTranasction;

	ModeOfTransaction(int modeOfTranasction) {
		this.modeOfTranasction = modeOfTranasction;
	}

	public int getModeOfTransaction() {
		return modeOfTranasction;
	}
}

