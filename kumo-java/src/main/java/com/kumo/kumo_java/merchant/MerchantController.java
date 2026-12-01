package com.kumo.kumo_java.merchant;

import java.security.NoSuchAlgorithmException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
public class MerchantController {

	private final MerchantService service;
	
	@PostMapping("/create-merchant")
//	@CrossOrigin(origins="http://13.48.201.255:5173")
	@ResponseStatus(HttpStatus.CREATED)
	public MerchantDTO createMerchant(@Valid @RequestBody MerchantDTO merchantDTO) throws NoSuchAlgorithmException {		
		return service.createMerchant(merchantDTO, merchantDTO.getPassword());
	}
	
	@DeleteMapping("/delete-merchant/{email}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteMerchant(@PathVariable("email") String email) {
		service.removeMerchantByEmail(email);
	}
	
	@GetMapping("/confirm-token")
	public ResponseEntity<String> confirmToken(@RequestParam("token") String token) {
		service.confirmUser(token);
		return ResponseEntity.ok("Token confirmed successfully! Your account is now activated!");
		
	}
	
	@PostMapping("/forgot-password/{email}")
	@ResponseStatus(HttpStatus.OK)
	public ResponseEntity<String> sendToken(@PathVariable("email") String email) 
	        throws NoSuchAlgorithmException {
		service.sendResetToken(email);
		return ResponseEntity.ok("Password reset email sent!");
	}
	
	@PutMapping("/reset-password")
	public ResponseEntity<String> resetUserPassword(
			@RequestParam("token") String token,
	        @RequestParam("email") String email,
	        @RequestParam("password") String password) throws NoSuchAlgorithmException {
		
		service.resetMerchantPassword(token, email, password);
		return ResponseEntity.ok("Password reset for user " + email + " successful!");
	}
		
}