package com.locauto.backend.domain.user.application.port.out;

import java.util.Optional;

import com.locauto.backend.domain.user.application.dto.model.UserModel;
import com.locauto.backend.domain.user.application.dto.model.AppUserModel;
import com.locauto.backend.domain.user.domain.User;

public interface UserRepository {
	Optional<User> getUserBySupaUid(String supaUid);


	Optional<UserModel> getUserByAccountKey(String accountKeyValue);

	boolean isExistByUserId(String userId);

	void createUser(String userId);

	Optional<AppUserModel> loadAppUserBySupaUid(String supaUid);

}
