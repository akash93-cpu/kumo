package com.kumo.kumo_java.token;

import java.util.Optional;
import org.springframework.stereotype.Service;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class TokenServiceMerchant {
	
	private final TokenRepoMerchant tokenRepoMerchant;
	
	public Optional<TokenEntityMerchant> findByToken(String token) {
		return tokenRepoMerchant.findByToken(token);
	}
	
	public void save(TokenEntityMerchant token) {
		tokenRepoMerchant.save(token);
	}

}