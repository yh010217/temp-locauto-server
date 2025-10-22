package com.locauto.backend.domain.user.application;

import com.locauto.backend.common.exception.InvalidAccountKeyException;

public class AccountKeyParser {
	public static String parseAccountKey(String accountKey) {
		if (accountKey.startsWith("cli_")) {
			return accountKey.substring(4);
		} else {
			throw InvalidAccountKeyException.notStartWithCli();
		}
	}
}
