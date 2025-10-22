package com.locauto.backend.domain.project.application.dto.glossary;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GlossaryListResult {
	List<GlossaryListResultUnit> glossaryList;
}
