package com.locauto.backend.common.exception;

public class AssetItemNotFoundException extends RuntimeException{
	public AssetItemNotFoundException(){
		super("AssetItem not found, maybe Change didn't apply existing item's id");
	}
	// TODO : Add constructor with message and cause
}
