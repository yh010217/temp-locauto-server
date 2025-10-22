package com.locauto.backend.common.enums;

public enum AssetItemStatus {
	ACTIVE,UNUSED,ALL;

	public static AssetItemStatus fromString(String status) {
		for (AssetItemStatus assetItemStatus : AssetItemStatus.values()) {
			if (assetItemStatus.name().equalsIgnoreCase(status)) {
				return assetItemStatus;
			}
		}
		throw new IllegalArgumentException("Unknown status: " + status);
	}
}
