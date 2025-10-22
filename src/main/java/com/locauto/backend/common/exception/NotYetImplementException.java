package com.locauto.backend.common.exception;

public class NotYetImplementException extends RuntimeException{
	public NotYetImplementException() {
		super("아직 구현 안함");
	}
}
