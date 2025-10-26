package com.locauto.backend.common.exception;

public class LambdaInvokeFailException extends RuntimeException{
	public LambdaInvokeFailException() {
		super("Lambda invocation failed");
	}
}
