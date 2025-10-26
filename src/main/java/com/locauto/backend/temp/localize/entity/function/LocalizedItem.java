package com.locauto.backend.temp.localize.entity.function;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class LocalizedItem {
	private String label;
	private String sourceText;
	private String translatedText;
}
