package com.kumo.kumo_java.token;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenRepoMerchant extends JpaRepository<TokenEntityMerchant, Long> {
	
	Optional<TokenEntityMerchant> findByToken(String token);
	
}