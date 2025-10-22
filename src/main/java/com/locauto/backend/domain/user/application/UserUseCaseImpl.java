package com.locauto.backend.domain.user.application;

import org.springframework.stereotype.Service;

import com.locauto.backend.domain.user.application.port.in.UserUseCase;
import com.locauto.backend.domain.user.application.port.out.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserUseCaseImpl implements UserUseCase {

	private final UserRepository userRepository;
	@Override
	public void createUser(String userId) {
		if(userRepository.isExistByUserId(userId)) {
			throw new IllegalArgumentException("User already exists");
		}
		userRepository.createUser(userId);
	}
}
