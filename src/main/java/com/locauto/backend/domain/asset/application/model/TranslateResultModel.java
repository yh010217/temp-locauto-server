package com.locauto.backend.domain.asset.application.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.Getter;
import lombok.Setter;

@Getter
public class TranslateResultModel {
	@Setter
	Integer statusCode = 200;
	List<TranslateSaveUnit> success = new ArrayList<>();
	List<TranslateFailUnit> fail = new ArrayList<>();
	Set<Long> successIds=new HashSet<>();

	public void addSuccess(TranslateSaveUnit successUnit) {
		this.success.add(successUnit);
		this.successIds.add(successUnit.getAssetId());
	}
	public void addFail(TranslateFailUnit fail) {
		this.fail.add(fail);
	}
}
