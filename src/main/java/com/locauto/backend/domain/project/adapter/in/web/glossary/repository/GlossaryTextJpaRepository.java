package com.locauto.backend.domain.project.adapter.in.web.glossary.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.project.adapter.out.persistence.glossary.entity.GlossaryJpaEntity;
import com.locauto.backend.domain.project.adapter.out.persistence.glossary.entity.GlossaryTextJpaEntity;

public interface GlossaryTextJpaRepository extends JpaRepository<GlossaryTextJpaEntity, Long> {
	@Query("SELECT g FROM GlossaryTextJpaEntity g WHERE g.glossary IN :glossaryJpaList")
	List<GlossaryTextJpaEntity> findByGlossaries(List<GlossaryJpaEntity> glossaryJpaList);


	List<GlossaryTextJpaEntity> findByGlossary(GlossaryJpaEntity glossaryJpa);

	@Query("SELECT g FROM GlossaryTextJpaEntity g WHERE g.glossary IN :glossaryJpaList AND g.language IN :languages")
	List<GlossaryTextJpaEntity> findByGlossariesAndLanguages
		(List<GlossaryJpaEntity> glossaryJpaList, List<Language> languages);
}
