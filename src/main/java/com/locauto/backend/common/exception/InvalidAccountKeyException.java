package com.locauto.backend.common.exception;

public class InvalidAccountKeyException extends RuntimeException {
	public InvalidAccountKeyException(String accountKey) {
		super("Invalid account key format: " + accountKey);
	}

	public static InvalidAccountKeyException notStartWithCli() {
		return new InvalidAccountKeyException("Account key must start with 'cli_'");
	}
}
