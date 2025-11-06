package com.aschmid.vocabtrainer.deck;

import com.aschmid.vocabtrainer.chapter.Chapter;
import com.aschmid.vocabtrainer.chapter.ChapterRepository;
import com.aschmid.vocabtrainer.chapter.word.ChapterWord;
import com.aschmid.vocabtrainer.chapter.word.ChapterWordRepository;
import com.aschmid.vocabtrainer.common.LanguageCode;
import com.aschmid.vocabtrainer.common.PartOfSpeech;
import com.aschmid.vocabtrainer.config.KeycloakTestConfig;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermission;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermissionRepository;
import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import com.aschmid.vocabtrainer.word.form.WordForm;
import com.aschmid.vocabtrainer.word.form.WordFormRepository;
import com.aschmid.vocabtrainer.word.progress.WordProgress;
import com.aschmid.vocabtrainer.word.progress.WordProgressRepository;
import com.aschmid.vocabtrainer.word.translation.WordTranslation;
import com.aschmid.vocabtrainer.word.translation.WordTranslationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Integration tests for cascade delete functionality Tests that deleting a deck also deletes all related entities
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(KeycloakTestConfig.class)
@Transactional
class DeckServiceCascadeDeleteTest {

  private static final String TEST_USER_ID = "test-user-id-123";
  private static final String OTHER_USER_ID = "other-user-id-456";

  @Autowired
  private DeckService deckService;

  @Autowired
  private DeckRepository deckRepository;

  @Autowired
  private ChapterRepository chapterRepository;

  @Autowired
  private WordRepository wordRepository;

  @Autowired
  private WordTranslationRepository wordTranslationRepository;

  @Autowired
  private WordFormRepository wordFormRepository;

  @Autowired
  private WordProgressRepository wordProgressRepository;

  @Autowired
  private ChapterWordRepository chapterWordRepository;

  @Autowired
  private DeckUserPermissionRepository deckUserPermissionRepository;

  private Authentication mockAuthentication;

  @BeforeEach
  void setUp() {
    wordProgressRepository.deleteAll();
    wordFormRepository.deleteAll();
    wordTranslationRepository.deleteAll();
    chapterWordRepository.deleteAll();
    wordRepository.deleteAll();
    chapterRepository.deleteAll();
    deckUserPermissionRepository.deleteAll();
    deckRepository.deleteAll();

    mockAuthentication = mock(Authentication.class);
    Jwt mockJwt = mock(Jwt.class);
    when(mockJwt.getSubject()).thenReturn(TEST_USER_ID);
    when(mockAuthentication.getPrincipal()).thenReturn(mockJwt);
  }

  @Test
  void testDeleteDeck_ShouldCascadeDeleteAllRelatedEntities() {
    // Given: Create a complete deck structure
    Deck deck = createTestDeck();
    Chapter chapter1 = createTestChapter(deck, "Chapter 1", 1);
    Chapter chapter2 = createTestChapter(deck, "Chapter 2", 2);

    Word word1 = createTestWord(deck, "Hund");
    Word word2 = createTestWord(deck, "Katze");
    Word word3 = createTestWord(deck, "Maus");

    // Add translations
    createTestTranslation(word1, "Dog");
    createTestTranslation(word2, "Cat");
    createTestTranslation(word3, "Mouse");

    // Add forms
    createTestForm(word1, "Hunde", "PLURAL");
    createTestForm(word2, "Katzen", "PLURAL");

    // Add progress
    createTestProgress(word1, TEST_USER_ID);
    createTestProgress(word2, TEST_USER_ID);
    createTestProgress(word3, OTHER_USER_ID);

    // Add chapter-word relations
    createTestChapterWord(chapter1, word1);
    createTestChapterWord(chapter1, word2);
    createTestChapterWord(chapter2, word2);
    createTestChapterWord(chapter2, word3);

    // Add deck permissions
    createTestPermission(deck, OTHER_USER_ID, DeckRole.VIEWER);

    Long deckId = deck.getId();

    // Count entities before deletion
    long chapterCountBefore = chapterRepository.count();
    long wordCountBefore = wordRepository.count();
    long translationCountBefore = wordTranslationRepository.count();
    long formCountBefore = wordFormRepository.count();
    long progressCountBefore = wordProgressRepository.count();
    long chapterWordCountBefore = chapterWordRepository.count();
    long permissionCountBefore = deckUserPermissionRepository.count();

    assertThat(chapterCountBefore).isEqualTo(2);
    assertThat(wordCountBefore).isEqualTo(3);
    assertThat(translationCountBefore).isEqualTo(3);
    assertThat(formCountBefore).isEqualTo(2);
    assertThat(progressCountBefore).isEqualTo(3);
    assertThat(chapterWordCountBefore).isEqualTo(4);
    assertThat(permissionCountBefore).isEqualTo(1);

    // When: Delete the deck
    deckService.delete(deckId, mockAuthentication);

    // Then: All related entities should be deleted
    assertThat(deckRepository.findById(deckId)).isEmpty();
    assertThat(chapterRepository.count()).isZero();
    assertThat(wordRepository.count()).isZero();
    assertThat(wordTranslationRepository.count()).isZero();
    assertThat(wordFormRepository.count()).isZero();
    assertThat(wordProgressRepository.count()).isZero();
    assertThat(chapterWordRepository.count()).isZero();
    assertThat(deckUserPermissionRepository.count()).isZero();
  }

  private Deck createTestDeck() {
    return deckRepository.save(Deck.builder()
        .title("Test Deck")
        .description("Test Description")
        .language(LanguageCode.DEU)
        .isShared(false)
        .createdBy(TEST_USER_ID)
        .build());
  }

  private Chapter createTestChapter(Deck deck, String title, int orderIndex) {
    return chapterRepository.save(Chapter.builder()
        .deck(deck)
        .title(title)
        .orderIndex(orderIndex)
        .build());
  }

  private Word createTestWord(Deck deck, String baseForm) {
    return wordRepository.save(Word.builder()
        .deck(deck)
        .baseForm(baseForm)
        .partOfSpeech(PartOfSpeech.NOUN)
        .build());
  }

  private WordTranslation createTestTranslation(Word word, String translation) {
    return wordTranslationRepository.save(WordTranslation.builder()
        .word(word)
        .translation(translation)
        .build());
  }

  private WordForm createTestForm(Word word, String form, String formType) {
    return wordFormRepository.save(WordForm.builder()
        .word(word)
        .formValue(form)
        .formType(formType)
        .build());
  }

  private WordProgress createTestProgress(Word word, String userId) {
    return wordProgressRepository.save(WordProgress.builder()
        .word(word)
        .userId(userId)
        .build());
  }

  private ChapterWord createTestChapterWord(Chapter chapter, Word word) {
    return chapterWordRepository.save(ChapterWord.builder()
        .chapter(chapter)
        .word(word)
        .build());
  }

  private DeckUserPermission createTestPermission(Deck deck, String userId, DeckRole role) {
    return deckUserPermissionRepository.save(DeckUserPermission.builder()
        .deck(deck)
        .userId(userId)
        .role(role)
        .build());
  }

  @Test
  void testDeleteDeck_WithNoRelatedEntities_ShouldSucceed() {
    // Given: Create a deck without any related entities
    Deck deck = createTestDeck();
    Long deckId = deck.getId();

    // When: Delete the deck
    deckService.delete(deckId, mockAuthentication);

    // Then: Deck should be deleted
    assertThat(deckRepository.findById(deckId)).isEmpty();
  }

  @Test
  void testDeleteDeck_WithOnlyChapters_ShouldSucceed() {
    // Given: Create a deck with only chapters (no words)
    Deck deck = createTestDeck();
    createTestChapter(deck, "Chapter 1", 1);
    createTestChapter(deck, "Chapter 2", 2);
    Long deckId = deck.getId();

    assertThat(chapterRepository.count()).isEqualTo(2);

    // When: Delete the deck
    deckService.delete(deckId, mockAuthentication);

    // Then: Deck and chapters should be deleted
    assertThat(deckRepository.findById(deckId)).isEmpty();
    assertThat(chapterRepository.count()).isZero();
  }

  @Test
  void testDeleteDeck_WithOnlyWords_ShouldSucceed() {
    // Given: Create a deck with only words (no chapters)
    Deck deck = createTestDeck();
    Word word1 = createTestWord(deck, "Test");
    createTestTranslation(word1, "Translation");
    createTestProgress(word1, TEST_USER_ID);
    Long deckId = deck.getId();

    assertThat(wordRepository.count()).isEqualTo(1);
    assertThat(wordTranslationRepository.count()).isEqualTo(1);
    assertThat(wordProgressRepository.count()).isEqualTo(1);

    // When: Delete the deck
    deckService.delete(deckId, mockAuthentication);

    // Then: Everything should be deleted
    assertThat(deckRepository.findById(deckId)).isEmpty();
    assertThat(wordRepository.count()).isZero();
    assertThat(wordTranslationRepository.count()).isZero();
    assertThat(wordProgressRepository.count()).isZero();
  }

  @Test
  void testDeleteDeck_MultipleDecks_ShouldOnlyDeleteSpecifiedDeck() {
    // Given: Create two decks with their own entities
    Deck deck1 = createTestDeck();
    Deck deck2 = deckRepository.save(Deck.builder()
        .title("Deck 2")
        .language(LanguageCode.ENG)
        .isShared(false)
        .createdBy(TEST_USER_ID)
        .build());

    Word word1 = createTestWord(deck1, "Word1");
    Word word2 = createTestWord(deck2, "Word2");
    createTestTranslation(word1, "Translation1");
    createTestTranslation(word2, "Translation2");

    Long deck1Id = deck1.getId();

    // When: Delete only deck1
    deckService.delete(deck1Id, mockAuthentication);

    // Then: Only deck1 and its entities should be deleted
    assertThat(deckRepository.findById(deck1Id)).isEmpty();
    assertThat(deckRepository.findById(deck2.getId())).isPresent();
    assertThat(wordRepository.count()).isEqualTo(1);
    assertThat(wordRepository.findById(word2.getId())).isPresent();
    assertThat(wordTranslationRepository.count()).isEqualTo(1);
  }
}
