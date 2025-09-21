classDiagram
direction BT
class AbstractWord {
  - String notes
  - String baseForm
  - String scriptForm
  - String partOfSpeech
  - LocalDateTime createdDate
  - LocalDateTime lastModifiedDate
  - Long id
  - String transliteration
}
class AbstractWordForm {
  - Long id
  - LocalDateTime createdDate
  - String formValue
  - String formType
  - LocalDateTime lastModifiedDate
}
class AbstractWordProgress {
  - LocalDate nextReviewDue
  - Float easeFactor
  - LocalDateTime createdDate
  - Integer repetitions
  - Long version
  - LocalDate lastReviewed
  - LocalDateTime lastModifiedDate
  - Integer intervalDays
  - Long id
}
class AbstractWordTranslation {
  - LocalDateTime lastModifiedDate
  - Long id
  - LocalDateTime createdDate
  - LanguageCode language
  - String translation
}
class AuthenticationController {
  - AuthenticationService service
}
class AuthenticationService {
  - String activationUrl
  - RoleRepository roleRepository
  - TokenRepository tokenRepository
  - JwtService jwtService
  - UserRepository userRepository
  - EmailService emailService
  - PasswordEncoder passwordEncoder
  - AuthenticationManager authenticationManager
}
class Chapter {
  - Deck deck
  - LocalDateTime lastModifiedDate
  - Integer orderIndex
  - String title
  - LocalDateTime createdDate
  - Long id
}
class ChapterSharedWord {
  - Long id
  - SharedWord sharedWord
  - Chapter chapter
  - LocalDateTime createdDate
  - LocalDateTime lastModifiedDate
}
class ChapterUserWord {
  - UserWord userWord
  - Long id
  - LocalDateTime createdDate
  - LocalDateTime lastModifiedDate
  - Chapter chapter
}
class Deck {
  - LocalDateTime createdDate
  - LocalDateTime lastModifiedDate
  - Boolean isShared
  - Long id
  - User createdBy
  - String description
  - String title
}
class DeckRole {
<<enumeration>>
  +  EDITOR
  +  OWNER
  +  VIEWER
}
class DeckUserPermission {
  - Deck deck
  - User user
  - LocalDateTime createdDate
  - LocalDateTime lastModifiedDate
  - DeckRole role
  - Long id
}
class EmailService {
  - SpringTemplateEngine templateEngine
  - JavaMailSender mailSender
}
class JwtFilter {
  - JwtService jwtService
  - UserDetailsService userDetailsService
}
class JwtService {
  - String secretKey
  - long jwtExpiration
}
class LanguageCode {
<<enumeration>>
  +  CZE
  +  GRE
  +  ARA
  +  VIE
  +  ENG
  +  THA
  +  TUR
  - String displayName
  +  CHI
  +  FIN
  +  HUN
  +  ITA
  +  SPA
  +  KOR
  +  JPN
  +  FRA
  +  NLD
  +  DAN
  +  RUS
  - String code
  +  RON
  +  POL
  +  UND
  +  SWE
  +  NOR
  +  DEU
  +  POR
  +  HEB
  +  SVK
}
class Role {
  - Long id
  - List~User~ users
  - LocalDateTime lastModifiedDate
  - String name
  - LocalDateTime creationDate
}
class RoleRepository {
<<Interface>>

}
class SecurityConfig {
  - JwtFilter jwtAuthFilter
  - AuthenticationProvider authenticationProvider
}
class SharedWord {
  - Deck deck
}
class SharedWordForm {
  - SharedWord sharedWord
}
class SharedWordProgress {
  - SharedWord sharedWord
  - User user
}
class SharedWordTranslation {
  - SharedWord sharedWord
}
class Token {
  - LocalDateTime createdAt
  - User user
  - LocalDateTime validatedAt
  - String value
  - Long id
  - LocalDateTime expiresAt
}
class TokenRepository {
<<Interface>>

}
class User {
  - LocalDateTime lastModifiedDate
  - String lastName
  - boolean accountLocked
  - String username
  - LocalDate dateOfBirth
  - List~Role~ roles
  - Long id
  - String email
  - String firstName
  - String password
  - LocalDateTime creationDate
  - boolean enabled
}
class UserDetailsServiceImpl {
  - UserRepository repository
}
class UserRepository {
<<Interface>>

}
class UserWord {
  - User user
}
class UserWordForm {
  - UserWord userWord
}
class UserWordProgress {
  - UserWord userWord
}
class UserWordTranslation {
  - UserWord userWord
}

AbstractWordTranslation "1" *--> "language 1" LanguageCode 
AuthenticationController "1" *--> "service 1" AuthenticationService 
AuthenticationService "1" *--> "emailService 1" EmailService 
AuthenticationService "1" *--> "jwtService 1" JwtService 
AuthenticationService "1" *--> "roleRepository 1" RoleRepository 
AuthenticationService "1" *--> "tokenRepository 1" TokenRepository 
AuthenticationService "1" *--> "userRepository 1" UserRepository 
Chapter "1" *--> "deck 1" Deck 
ChapterSharedWord "1" *--> "chapter 1" Chapter 
ChapterSharedWord "1" *--> "sharedWord 1" SharedWord 
ChapterUserWord "1" *--> "chapter 1" Chapter 
ChapterUserWord "1" *--> "userWord 1" UserWord 
Deck "1" *--> "createdBy 1" User 
DeckUserPermission "1" *--> "deck 1" Deck 
DeckUserPermission "1" *--> "role 1" DeckRole 
DeckUserPermission "1" *--> "user 1" User 
JwtFilter "1" *--> "jwtService 1" JwtService 
Role "1" *--> "users *" User 
SecurityConfig "1" *--> "jwtAuthFilter 1" JwtFilter 
SharedWord  -->  AbstractWord 
SharedWord "1" *--> "deck 1" Deck 
SharedWordForm  -->  AbstractWordForm 
SharedWordForm "1" *--> "sharedWord 1" SharedWord 
SharedWordProgress  -->  AbstractWordProgress 
SharedWordProgress "1" *--> "sharedWord 1" SharedWord 
SharedWordProgress "1" *--> "user 1" User 
SharedWordTranslation  -->  AbstractWordTranslation 
SharedWordTranslation "1" *--> "sharedWord 1" SharedWord 
Token "1" *--> "user 1" User 
User "1" *--> "roles *" Role 
UserDetailsServiceImpl "1" *--> "repository 1" UserRepository 
UserWord  -->  AbstractWord 
UserWord "1" *--> "user 1" User 
UserWordForm  -->  AbstractWordForm 
UserWordForm "1" *--> "userWord 1" UserWord 
UserWordProgress  -->  AbstractWordProgress 
UserWordProgress "1" *--> "userWord 1" UserWord 
UserWordTranslation  -->  AbstractWordTranslation 
UserWordTranslation "1" *--> "userWord 1" UserWord 
