package com.locauto.backend.domain.project.domain;

import java.time.LocalDateTime;
import java.util.List;

import com.locauto.backend.common.enums.Language;
import com.locauto.backend.domain.user.domain.User;

public class Project {
	private long projectId;

	private MetaData meta;

	private User projectUser;

	private String rules;

	private List<Language> supportLanguages;

	private String name;

	private String description;
	private int credit;
	private LocalDateTime lastUpdatedAt;


	private Project(Builder builder) {
		this.projectId = builder.projectId;
		this.meta = builder.meta;
		this.projectUser = builder.projectUser;
		this.rules = builder.rules;
		this.supportLanguages = builder.supportLanguages;
		this.name = builder.name;
		this.description = builder.description;
		this.credit = builder.credit;
		this.lastUpdatedAt = builder.lastUpdatedAt;
	}

	public static class Builder {
		private long projectId;
		private MetaData meta;
		private User projectUser;
		private String rules;
		private List<Language> supportLanguages;
		private String name;

		private String description;
		private int credit;
		private LocalDateTime lastUpdatedAt;


		public Builder projectId(long id) { this.projectId = id; return this; }
		public Builder meta(MetaData meta) { this.meta = meta; return this; }
		public Builder projectUser(User user) { this.projectUser = user; return this; }
		public Builder rules(String rules) { this.rules = rules; return this; }
		public Builder name(String name) { this.name = name; return this; }
		public Builder projectLanguages(List<Language> languages) { this.supportLanguages = languages; return this; }
		public Builder description(String description) { this.description = description; return this; }
		public Builder credit(int credit) { this.credit = credit; return this; }
		public Builder lastUpdatedAt(LocalDateTime lastUpdatedAt) { this.lastUpdatedAt = lastUpdatedAt; return this; }

		public Project build() { return new Project(this); }
	}



	public boolean validateUser(User compareUser){
		return projectUser.equals(compareUser);
	}

	public long getProjectId() {
		return projectId;
	}

	public Language getOriginalLanguage(){
		return meta.getOriginalLanguage();
	}

	public int getVersionNumber(){
		return meta.getVersionNumber();
	}
	public String getRules() {
		return rules;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<Language> getSupportLanguages() {
		return supportLanguages;
	}

	public String getDescription() {
		return description;
	}

	public int getCredit() {
		return credit;
	}

	public LocalDateTime getLastUpdatedAt() {
		return lastUpdatedAt;
	}
}
