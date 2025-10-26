package com.locauto.backend.domain.asset.application.port.out;

import java.util.List;
import java.util.Optional;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.application.dto.table.get.TableListCommand;
import com.locauto.backend.domain.asset.application.dto.table.get.TablePagingCondition;
import com.locauto.backend.domain.asset.application.model.AssetItemModel;
import com.locauto.backend.domain.asset.application.model.AssetItemToTranslateModel;
import com.locauto.backend.domain.asset.application.model.AssetWithTranslationModel;
import com.locauto.backend.domain.asset.application.model.NotTranslatedItems;
import com.locauto.backend.domain.asset.application.model.RowUpdateModel;
import com.locauto.backend.domain.asset.application.model.TranslateSaveUnit;
import com.locauto.backend.domain.project.domain.Project;
import com.locauto.backend.temp.localize.entity.function.LocalizedItem;

public interface TableRepository {
	List<AssetWithTranslationModel> getAssetItemsWithTranslations(TableListCommand tableCommand, Project project,
		List<Language> languages);

	void updateTableRow(AssetItemModel assetItem, RowUpdateModel rowUpdateModel);

	Optional<AssetItemModel> findAssetItemById(Long rowId, Project project);

	List<AssetItemModel> findAssetItemsByIdsAndProject(List<Long> rowIds, Project project);

	List<AssetItemModel> findAllAssetItemsByProject(Project project);

	List<AssetItemToTranslateModel> findOriginalAssetItemsByIds(List<AssetItemModel> assetItems, Project project);

	int getTableCount(TablePagingCondition condition, Project project);

	void saveSelectedTranslatedText(List<TranslateSaveUnit> translatedTextList, List<Long> rowIds,
		List<Language> languages, Project project);

	void saveTranslatedRequest(List<LocalizedItem> localizedItems, Language language,Project project);

	NotTranslatedItems findNotTranslatedAssetItems
		(List<AssetItemModel> assetItems, List<Language> languages, Project project);
}
