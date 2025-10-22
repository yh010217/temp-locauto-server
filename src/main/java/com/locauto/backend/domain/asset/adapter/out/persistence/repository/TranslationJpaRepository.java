package com.locauto.backend.domain.asset.adapter.out.persistence.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.asset.adapter.out.persistence.entity.TranslationJpaEntity;

public interface TranslationJpaRepository extends JpaRepository<TranslationJpaEntity, Long> {
	@Query("""
		    SELECT t
		    FROM TranslationJpaEntity t
		    WHERE t.assetItem.id IN :assetItemIds AND t.assetItem.enabled = true
		    AND t.enabled = true
		""")
	List<TranslationJpaEntity> findByEnabledAssetItemIds(@Param("assetItemIds") List<Long> assetItemIds);

	@Query("""
		    SELECT t
		    FROM TranslationJpaEntity t
		    WHERE t.assetItem.id IN :assetItemIds AND t.language IN :languages
		    	AND t.enabled = true
		""")
	List<TranslationJpaEntity> findByAssetItemIds(@Param("assetItemIds") List<Long> assetItemIds
		, @Param("languages") List<Language> languages);
	@Query("""
		    SELECT t
		    FROM TranslationJpaEntity t
		    WHERE t.assetItem.id IN :assetItemIds AND t.language = :language
		    	AND t.enabled = true
		""")
	List<TranslationJpaEntity> findByAssetItemIdsAndLanguage(@Param("assetItemIds") List<Long> assetItemIds
		, @Param("language") Language language);

	@Query("""
		    SELECT t
		    FROM TranslationJpaEntity t
		    WHERE t.assetItem.id = :assetItemId AND t.language IN :languages
		    	AND t.enabled = true
		""")
	List<TranslationJpaEntity> findByAssetItemId(@Param("assetItemId") Long assetItemId
		, @Param("languages") Set<Language> languages);
}
