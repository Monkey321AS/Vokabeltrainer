package com.aschmid.vocabtrainer.authentication;

import com.aschmid.vocabtrainer.authentication.dto.AuthenticationRequestDto;
import com.aschmid.vocabtrainer.authentication.dto.AuthenticationResponseDto;
import com.aschmid.vocabtrainer.authentication.dto.RegistrationRequestDto;
import com.aschmid.vocabtrainer.email.EmailService;
import com.aschmid.vocabtrainer.email.EmailTemplate;
import com.aschmid.vocabtrainer.role.RoleRepository;
import com.aschmid.vocabtrainer.security.JwtService;
import com.aschmid.vocabtrainer.token.Token;
import com.aschmid.vocabtrainer.token.TokenRepository;
import com.aschmid.vocabtrainer.user.User;
import com.aschmid.vocabtrainer.user.UserRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;
  private final UserRepository userRepository;
  private final TokenRepository tokenRepository;
  private final EmailService emailService;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  @Value("${application.mailing.frontend.activation-url}")
  private String activationUrl;

  public void register(RegistrationRequestDto request) throws MessagingException {

    var userRole = roleRepository.findByName("USER")
        .orElseThrow(() -> new IllegalStateException("USER role was not initialized"));
    var user = User.builder().firstName(request.getFirstName()).lastName(request.getLastName())
        .email(request.getEmail()).password(passwordEncoder.encode(request.getPassword())).accountLocked(false)
        .enabled(false).roles(List.of(userRole)).build();
    userRepository.save(user);
    sendValidationEmail(user);
  }

  private void sendValidationEmail(User user) throws MessagingException {
    var newToken = generateAndSaveActivationToken(user);
    emailService.sendEmail(user.getEmail(), user.getFullName(), EmailTemplate.ACTIVATE_ACCOUNT, activationUrl, newToken,
        "Aktiviere dein Konto");
  }

  private String generateAndSaveActivationToken(User user) {
    String generatedToken = generateActivationCode(6);
    var token = Token.builder().value(generatedToken).createdAt(LocalDateTime.now())
        .expiresAt(LocalDateTime.now().plusMinutes(15)).user(user).build();
    tokenRepository.save(token);
    return generatedToken;
  }

  private String generateActivationCode(int length) {
    String characters = "0123456789";
    StringBuilder codeBuilder = new StringBuilder();
    SecureRandom random = new SecureRandom();
    for (int i = 0; i < length; i++) {
      int randomIndex = random.nextInt(characters.length());
      codeBuilder.append(characters.charAt(randomIndex));
    }
    return codeBuilder.toString();
  }

  public AuthenticationResponseDto authenticate(AuthenticationRequestDto request) {
    var auth = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
    var claims = new HashMap<String, Object>();
    var user = ((User) auth.getPrincipal());
    claims.put("fullName", user.getFullName());
    var jwtToken = jwtService.generateToken(claims, user);
    return AuthenticationResponseDto.builder().token(jwtToken).build();
  }

  //@Transactional
  public void activateAccount(String token) throws MessagingException {
    Token savedToken = tokenRepository.findByValue(token)
        .orElseThrow(() -> new RuntimeException("Invalid Token"));
    if (LocalDateTime.now().isAfter(savedToken.getExpiresAt())) {
      sendValidationEmail(savedToken.getUser());
      throw new RuntimeException("Activation token expired. A new token has been sent to your email.");
    }
    var user = userRepository.findById(savedToken.getUser().getId())
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    user.setEnabled(true);
    userRepository.save(user);
    savedToken.setValidatedAt(LocalDateTime.now());
    tokenRepository.save(savedToken);
  }
}
