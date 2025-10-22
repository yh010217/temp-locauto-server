package com.locauto.backend.domain.asset.application.port.in;

import com.locauto.backend.common.enums.LocalizeRange;
import com.locauto.backend.domain.asset.application.dto.localize.CliLocalizeResult;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.SelectedLocalizeCommand;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.SelectedLocalizeResult;

public interface TranslateUseCase {
	SelectedLocalizeResult localizeSelectedTable(SelectedLocalizeCommand command, Long projectId, String supaUid);

	CliLocalizeResult localizeCli(LocalizeRange range,Long projectId, String accountKey);
}
