package com.locauto.backend.common.exception;

public class UserNotFoundException extends RuntimeException {
	public UserNotFoundException(String supaUid) {
		super("User not found with user uid: " + supaUid);
	}
}
