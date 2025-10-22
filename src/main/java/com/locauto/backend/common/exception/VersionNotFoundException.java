package com.locauto.backend.common.exception;

public class VersionNotFoundException extends RuntimeException{
	public VersionNotFoundException() {
		super("Version not found");
	}
}
