package com.example.scheduler.Service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.scheduler.Entity.UserInfoEntity;
import com.example.scheduler.Repository.UserInfoRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UserInfoRepository userRepository;

	public CustomUserDetailsService(UserInfoRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// ユーザー名で UserEntity を取得
		UserInfoEntity userEntity = userRepository.findByUsername(username);
		if (userEntity == null) {
			throw new UsernameNotFoundException("User not found");
		}
		return userEntity; // UserEntity を返す
	}
}