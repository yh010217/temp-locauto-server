package com.locauto.backend.domain.asset.application.port.in;

import java.util.List;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.table.get.TableListResult;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.SelectedLocalizeCommand;
import com.locauto.backend.domain.asset.application.dto.table.localize.selected.SelectedLocalizeResult;
import com.locauto.backend.domain.asset.application.dto.table.localize.row.RowLocalizeCommand;
import com.locauto.backend.domain.asset.application.dto.table.get.TableListCommand;
import com.locauto.backend.domain.asset.application.dto.table.update.RowUpdateCommand;
import com.locauto.backend.domain.asset.application.dto.table.localize.column.TranslatedColumnResult;
import com.locauto.backend.domain.asset.application.dto.table.localize.row.TranslatedRowResult;

public interface TableUseCase {
    TableListResult getTables(TableListCommand pagingRequest, Long projectId, String supaUid);

    void updateTableRow(RowUpdateCommand tableRow, Long projectId, String supaUid);

    void addTableColumn(Long projectId, String supaUid, Language language);
}
