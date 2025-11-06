package com.aschmid.vocabtrainer.word;

import com.aschmid.vocabtrainer.common.LanguageCode;
import com.aschmid.vocabtrainer.config.KeycloakTestConfig;
import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
import com.aschmid.vocabtrainer.word.dto.WordRequestDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration Tests für WordController mit Keycloak JWT Mocking KEIN echtes Keycloak nötig - JWT wird gemockt!
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(KeycloakTestConfig.class)
@Transactional
class WordControllerTest {

  private static final String TEST_USER_ID = "test-user-keycloak-id-123";

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private DeckRepository deckRepository;

  @Autowired
  private WordRepository wordRepository;

  private Deck testDeck;

  @BeforeEach
  void setUp() {
    // Cleanup
    wordRepository.deleteAll();
    deckRepository.deleteAll();

    // Create test deck with Keycloak user ID (String!)
    testDeck = Deck.builder()
        .title("Test Deck")
        .description("Test Description")
        .language(LanguageCode.DEU)
        .isShared(false)
        .createdBy(TEST_USER_ID)
        .build();
    testDeck = deckRepository.save(testDeck);
  }

  @Test
  void testCreateWord_WithJwtAuth_ShouldSucceed() throws Exception {
    // Given
    WordRequestDto request = new WordRequestDto(
        "Hund",           // baseForm
        "Hund",           // scriptForm
        null,             // transliteration
        "NOUN",           // partOfSpeech
        "Test Notes",     // notes
        List.of("Dog"),   // translations
        "Der Hund bellt", // context
        testDeck.getId(), // deckId
        null              // chapterId
    );

    // When & Then
    mockMvc.perform(post("/word")
            .with(jwt()
                .jwt(builder -> builder
                    .subject(TEST_USER_ID)
                    .claim("preferred_username", "testuser")
                    .claim("email", "test@example.com")
                )
            )
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isNumber());
  }

  @Test
  void testGetWordById_WithJwtAuth_ShouldReturnWord() throws Exception {
    // Given - Create a word first
    WordRequestDto createRequest = new WordRequestDto(
        "Katze",
        "Katze",
        null,
        "NOUN",
        null,
        List.of("Cat"),
        null,
        testDeck.getId(),
        null
    );

    String createResponse = mockMvc.perform(post("/word")
            .with(jwt().jwt(builder -> builder.subject(TEST_USER_ID)))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(createRequest)))
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    Long wordId = Long.parseLong(createResponse);

    // When & Then
    mockMvc.perform(get("/word/" + wordId)
            .with(jwt().jwt(builder -> builder.subject(TEST_USER_ID))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(wordId))
        .andExpect(jsonPath("$.baseForm").value("Katze"))
        .andExpect(jsonPath("$.partOfSpeech").value("NOUN"));
  }

  @Test
  void testGetWordsByDeck_WithJwtAuth_ShouldReturnPagedWords() throws Exception {
    // Given - Create multiple words
    for (int i = 0; i < 5; i++) {
      WordRequestDto request = new WordRequestDto(
          "Wort" + i,
          "Wort" + i,
          null,
          "NOUN",
          null,
          List.of("Word" + i),
          null,
          testDeck.getId(),
          null
      );

      mockMvc.perform(post("/word")
              .with(jwt().jwt(builder -> builder.subject(TEST_USER_ID)))
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isOk());
    }

    // When & Then
    mockMvc.perform(get("/word/deck/" + testDeck.getId())
            .param("page", "0")
            .param("size", "10")
            .with(jwt().jwt(builder -> builder.subject(TEST_USER_ID))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.content", hasSize(5)))
        .andExpect(jsonPath("$.totalElements").value(5))
        .andExpect(jsonPath("$.totalPages").value(1));
  }

  @Test
  void testCreateWord_WithoutAuth_ShouldReturn401() throws Exception {
    // Given
    WordRequestDto request = new WordRequestDto(
        "Hund",
        "Hund",
        null,
        "NOUN",
        null,
        List.of("Dog"),
        null,
        testDeck.getId(),
        null
    );

    // When & Then - Without JWT Token
    mockMvc.perform(post("/word")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testCreateWord_WithInvalidDeckId_ShouldReturn500() throws Exception {
    // Given
    WordRequestDto request = new WordRequestDto(
        "Hund",
        "Hund",
        null,
        "NOUN",
        null,
        List.of("Dog"),
        null,
        99999L, // Non-existent deck
        null
    );

    // When & Then - Backend throws EntityNotFoundException -> 404
    mockMvc.perform(post("/word")
            .with(jwt().jwt(builder -> builder.subject(TEST_USER_ID)))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("Deck not found with id: 99999"));
  }

  @Test
  void testGetAllTranslationsByWordId_WithJwtAuth_ShouldReturnTranslations() throws Exception {
    // Given - Create a word with multiple translations
    WordRequestDto createRequest = new WordRequestDto(
        "Hund",
        "Hund",
        null,
        "NOUN",
        "Test Notes",
        List.of("Dog", "Hound", "Pooch"),
        "Der Hund bellt",
        testDeck.getId(),
        null
    );

    String createResponse = mockMvc.perform(post("/word")
            .with(jwt().jwt(builder -> builder.subject(TEST_USER_ID)))
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(createRequest)))
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    Long wordId = Long.parseLong(createResponse);

    // When & Then - Get all translations for the word
    mockMvc.perform(get("/translation/word/" + wordId)
            .with(jwt().jwt(builder -> builder.subject(TEST_USER_ID))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$", hasSize(3)))
        .andExpect(jsonPath("$[0].translation").exists())
        .andExpect(jsonPath("$[0].context").value("Der Hund bellt"))
        .andExpect(jsonPath("$[0].wordId").value(wordId))
        .andExpect(jsonPath("$[1].translation").exists())
        .andExpect(jsonPath("$[2].translation").exists());
  }
}
