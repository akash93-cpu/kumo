package com.kumo.kumo_java.merchant;

import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.kumo.kumo_java.config.EmailService;
import com.kumo.kumo_java.customer.CustomerRepo;
import com.kumo.kumo_java.exceptions.BadRequestException;
import com.kumo.kumo_java.exceptions.NotFoundException;
import com.kumo.kumo_java.token.TokenEntityMerchant;
import com.kumo.kumo_java.token.TokenServiceMerchant;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.experimental.var;

@AllArgsConstructor
@Service
public class MerchantService {
	
	public final MerchantRepo repositoryM;
	public final CustomerRepo repoC;
	public final ModelMapper mapper;
	public final TokenServiceMerchant tokenServiceMerchant; 
	private final EmailService emailService;
	
	private MerchantDTO convertToData(MerchantEntity entity) {
		return mapper.map(entity, MerchantDTO.class);
	}
	
	private MerchantEntity convertToEntity(MerchantDTO convertToData) {
		return mapper.map(convertToData, MerchantEntity.class);
	}
	
	public MerchantEntity findAnyByEmail(String email) {
		return repositoryM.findByEmail(email)
				.orElse(null);
	}
	
	private MerchantEntity findOrThrow(final String email) {
		
		return repositoryM.findByEmail(email)
				.orElseThrow(() -> new NotFoundException("Merchant not found!"));
				
	}
	
	@Transactional
	public void removeMerchantByEmail(String email) {
		findOrThrow(email);
		repositoryM.deleteByEmail(email);
	}
	
	@SuppressWarnings("deprecation")
	public MerchantDTO createMerchant(MerchantDTO merchantDto, String password) throws NoSuchAlgorithmException {
		
		// this method will create the user in the system but will not enable the user
		
		if (password == null || password.isBlank()) {
			throw new IllegalArgumentException("Password required!");
		}
		String normalizedEmailString = merchantDto.getEmail().trim().toLowerCase();
		merchantDto.setEmail(normalizedEmailString);
		
		String normalizedUsernameString = merchantDto.getUserName().trim();
		merchantDto.setUserName(normalizedUsernameString);

		String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
		
		var user = convertToEntity(merchantDto);
		
		var existsEmail = repositoryM.existsByEmail(merchantDto.getEmail());
		var existsCustomerEmail = repoC.existsByEmail(normalizedEmailString);
		if (existsEmail) throw new BadRequestException("Email " + user.getEmail() + " is taken!");
		if (existsCustomerEmail) throw new BadRequestException("Email is already taken by customer!");
		
		var existsUsername = repositoryM.existsByUserName(merchantDto.getUserName());
		var existsCustomerUsername = repoC.existsByUserName(normalizedUsernameString);
		if (existsUsername) throw new BadRequestException("Username " + user.getUserName() + " is taken!");
		if (existsCustomerUsername) throw new BadRequestException("Username is already taken by customer!");
		
		var existsPhone = repositoryM.existsByPhone(merchantDto.getPhone());
		if (existsPhone) throw new BadRequestException("Phone " + user.getPhone() + " is taken!");
		
		user.setPassword(passwordHash);

		repositoryM.save(user);
		
		String token = UUID.randomUUID().toString();
		TokenEntityMerchant confirmationToken = new TokenEntityMerchant(
				token, LocalDateTime.now(), LocalDateTime.now().plusMinutes(15), user);
		tokenServiceMerchant.save(confirmationToken);
		emailService.sendSimpleEmail(merchantDto.getEmail(), token);
		
		return convertToData(user);
		
	}
	
	public void enableMerchant(MerchantEntity merchantE) {
		merchantE.setActive(true);
		repositoryM.save(merchantE);
	}
	
	public void sendResetToken(String email) throws NoSuchAlgorithmException {
		MerchantEntity merchant = findOrThrow(email);
		String tokenString = UUID.randomUUID().toString();
		TokenEntityMerchant resetToken = new TokenEntityMerchant(
	            tokenString,
	            LocalDateTime.now(),
	            LocalDateTime.now().plusMinutes(15),
	            merchant); 
	    tokenServiceMerchant.save(resetToken);
	    emailService.sendResetEmail(email, tokenString);
	}
	
	@Transactional
	public void confirmUser(String token) { 
		TokenEntityMerchant confirmToken = tokenServiceMerchant.findByToken(token)
				.orElseThrow(() -> new IllegalArgumentException("Invalid Token!"));
		
		if(confirmToken.getConfirmedAt() != null) {
			throw new IllegalStateException("Merchant user already confirmed!");
		}
		
		LocalDateTime expiresAt = confirmToken.getExpiresAt();
		
		if(expiresAt.isBefore(LocalDateTime.now())) {
			throw new IllegalStateException("Token expired!");
		}
		
		confirmToken.setConfirmedAt(LocalDateTime.now());
		tokenServiceMerchant.save(confirmToken);
		
		enableMerchant(confirmToken.getMerchant());
		
	}

	public void resetMerchantPassword(String token, String email, String password)
	 throws IllegalArgumentException, IllegalStateException {
		
		String regexPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
		MerchantEntity merchant = findOrThrow(email);
		
		TokenEntityMerchant confirmToken = tokenServiceMerchant.findByToken(token)
				.orElseThrow(() -> new IllegalArgumentException("Invalid Token!"));
		
		if (confirmToken.getConfirmedAt() != null) {
	        throw new IllegalStateException("Token already used!");
	    }

	    if (confirmToken.getExpiresAt().isBefore(LocalDateTime.now())) {
	        throw new IllegalStateException("Token expired!");
	    }

	    if (!confirmToken.getMerchant().getEmail().equals(email)) {
	        throw new IllegalArgumentException("Token does not match the provided email!");
	    }
	    
	    confirmToken.setConfirmedAt(LocalDateTime.now());
	    tokenServiceMerchant.save(confirmToken);
	    if (password == null || password.isBlank()) throw new IllegalArgumentException("Password cannot be blank!");
	    
	    if (!password.matches(regexPattern)) throw new IllegalArgumentException("Password not strong enough!");
	    
	    if (password.length() < 8 || password.length() > 16) throw new IllegalArgumentException("Password must be within 8 to 16 characters!");
	    
	    if (password != null && !password.isBlank()) {
	    	merchant.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
	    }
	    repositoryM.save(merchant);
		
	}
	
}
