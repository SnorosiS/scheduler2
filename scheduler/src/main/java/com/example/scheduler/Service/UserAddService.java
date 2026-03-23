package com.example.scheduler.Service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.scheduler.Entity.UserInfoEntity;
import com.example.scheduler.Form.UserAddForm;
import com.example.scheduler.Repository.UserInfoRepository;

@Service
public class UserAddService {

	@Autowired
	private UserInfoRepository userInfoRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private IdGeneratorService idGeneratorService;

	// 新規ユーザーを登録
	public void registerUser(UserInfoEntity userInfoEntity) {
		// パスワードをハッシュ化して設定
		userInfoEntity.setPasswordHash(passwordEncoder.encode(userInfoEntity.getPassword()));
		// ユーザーIDを採番
		userInfoEntity.setUserId(idGeneratorService.createUserId());
		userInfoEntity.setAdminRank("99");
		userInfoRepository.save(userInfoEntity); // バリデーション済みのUserEntityを保存
	}

	// ユーザー名でユーザーを検索
	public UserInfoEntity findByUsername(String username) {
		return userInfoRepository.findByUsername(username);
	}

	public void registerUser(UserAddForm userAddForm) {
		UserInfoEntity entity = new UserInfoEntity();
		UUID newUserId = idGeneratorService.createUserId();
		entity.setUserId(newUserId);
		entity.setAdminRank("99"); // デフォルトの管理者ランクを設定
		entity.setUsername(userAddForm.getUsername());
		entity.setPasswordHash(passwordEncoder.encode(userAddForm.getPassword()));
		entity.setCreatedBy(newUserId);
		entity.setCreatedAt(LocalDateTime.now());
		userInfoRepository.save(entity);
	}

	public boolean existsByUsername(String username) {
		return userInfoRepository.existsByUsername(username);
	}

}
