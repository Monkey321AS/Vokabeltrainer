package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.chapter.word.ChapterWord;
import com.aschmid.vocabtrainer.chapter.word.ChapterWordRepository;
import com.aschmid.vocabtrainer.common.LanguageCode;
import com.aschmid.vocabtrainer.common.PartOfSpeech;
import com.aschmid.vocabtrainer.config.KeycloakTestConfig;
import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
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
 * Integration tests for chapter cascade delete functionality Tests that words shared across multiple chapters are not
 * deleted
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(KeycloakTestConfig.class)
@Transactional
class ChapterServiceCascadeDeleteTest {

  private static final String TEST_USER_ID = "test-user-id-123";

  @Autowired
  private ChapterService chapterService;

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

  private Authentication mockAuthentication;

  @BeforeEach
  void setUp() {
    wordProgressRepository.deleteAll();
    wordFormRepository.deleteAll();
    wordTranslationRepository.deleteAll();
    chapterWordRepository.deleteAll();
    wordRepository.deleteAll();
    chapterRepository.deleteAll();
    deckRepository.deleteAll();

    mockAuthentication = mock(Authentication.class);
    Jwt mockJwt = mock(Jwt.class);
    when(mockJwt.getSubject()).thenReturn(TEST_USER_ID);
    when(mockAuthentication.getPrincipal()).thenReturn(mockJwt);
  }

  @Test
  void testDeleteChapter_WithoutWords_ShouldOnlyUnassignWords() {
    // Given: Chapter with words
    Deck deck = createTestDeck();
    Chapter chapter = createTestChapter(deck, "Chapter 1", 1);
    Word word1 = createTestWord(deck, "Hund");
    Word word2 = createTestWord(deck, "Katze");

    createTestChapterWord(chapter, word1);
    createTestChapterWord(chapter, word2);
    createTestTranslation(word1, "Dog");
    createTestTranslation(word2, "Cat");

    Long chapterId = chapter.getId();

    assertThat(chapterWordRepository.count()).isEqualTo(2);
    assertThat(wordRepository.count()).isEqualTo(2);

    // When: Delete chapter without cascade
    chapterService.delete(chapterId, mockAuthentication);

    // Then: Chapter and ChapterWord relations deleted, but words remain
    assertThat(chapterRepository.findById(chapterId)).isEmpty();
    assertThat(chapterWordRepository.count()).isZero();
    assertThat(wordRepository.count()).isEqualTo(2); // Words still exist!
    assertThat(wordTranslationRepository.count()).isEqualTo(2); // Translations still exist!
  }

  private Deck createTestDeck() {
    return deckRepository.save(Deck.builder()
        .title("Test Deck")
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

  private ChapterWord createTestChapterWord(Chapter chapter, Word word) {
    return chapterWordRepository.save(ChapterWord.builder()
        .chapter(chapter)
        .word(word)
        .build());
  }

  private WordTranslation createTestTranslation(Word word, String translation) {
    return wordTranslationRepository.save(WordTranslation.builder()
        .word(word)
        .translation(translation)
        .build());
  }

  @Test
  void testDeleteChapterWithWords_OnlyChapter_ShouldDeleteAllWords() {
    // Given: Chapter with words that are NOT in other chapters
    Deck deck = createTestDeck();
    Chapter chapter = createTestChapter(deck, "Chapter 1", 1);
    Word word1 = createTestWord(deck, "Hund");
    Word word2 = createTestWord(deck, "Katze");

    createTestChapterWord(chapter, word1);
    createTestChapterWord(chapter, word2);
    createTestTranslation(word1, "Dog");
    createTestTranslation(word2, "Cat");
    createTestProgress(word1, TEST_USER_ID);
    createTestProgress(word2, TEST_USER_ID);

    Long chapterId = chapter.getId();

    assertThat(wordRepository.count()).isEqualTo(2);
    assertThat(wordTranslationRepository.count()).isEqualTo(2);
    assertThat(wordProgressRepository.count()).isEqualTo(2);

    // When: Delete chapter WITH words
    chapterService.deleteWithWords(chapterId, mockAuthentication);

    // Then: Everything should be deleted
    assertThat(chapterRepository.findById(chapterId)).isEmpty();
    assertThat(chapterWordRepository.count()).isZero();
    assertThat(wordRepository.count()).isZero(); // Words deleted!
    assertThat(wordTranslationRepository.count()).isZero(); // Translations deleted!
    assertThat(wordProgressRepository.count()).isZero(); // Progress deleted!
  }

  private WordProgress createTestProgress(Word word, String userId) {
    return wordProgressRepository.save(WordProgress.builder()
        .word(word)
        .userId(userId)
        .build());
  }

  @Test
  void testDeleteChapterWithWords_WordInMultipleChapters_ShouldKeepWord() {
    // Given: Word is in TWO chapters
    Deck deck = createTestDeck();
    Chapter chapter1 = createTestChapter(deck, "Chapter 1", 1);
    Chapter chapter2 = createTestChapter(deck, "Chapter 2", 2);

    Word sharedWord = createTestWord(deck, "Shared");
    Word exclusiveWord = createTestWord(deck, "Exclusive");

    // SharedWord is in BOTH chapters
    createTestChapterWord(chapter1, sharedWord);
    createTestChapterWord(chapter2, sharedWord);

    // ExclusiveWord is only in chapter1
    createTestChapterWord(chapter1, exclusiveWord);

    createTestTranslation(sharedWord, "Shared Translation");
    createTestTranslation(exclusiveWord, "Exclusive Translation");
    createTestProgress(sharedWord, TEST_USER_ID);
    createTestProgress(exclusiveWord, TEST_USER_ID);

    Long chapter1Id = chapter1.getId();
    Long sharedWordId = sharedWord.getId();
    Long exclusiveWordId = exclusiveWord.getId();

    assertThat(wordRepository.count()).isEqualTo(2);
    assertThat(chapterWordRepository.count()).isEqualTo(3); // 2 for shared, 1 for exclusive

    // When: Delete chapter1 WITH words
    chapterService.deleteWithWords(chapter1Id, mockAuthentication);

    // Then:
    // - Chapter1 is deleted
    // - ExclusiveWord is deleted (was only in chapter1)
    // - SharedWord is NOT deleted (still in chapter2)
    assertThat(chapterRepository.findById(chapter1Id)).isEmpty();
    assertThat(chapterRepository.findById(chapter2.getId())).isPresent();

    assertThat(wordRepository.findById(exclusiveWordId)).isEmpty(); // Deleted!
    assertThat(wordRepository.findById(sharedWordId)).isPresent(); // Still exists!

    assertThat(wordRepository.count()).isEqualTo(1); // Only shared word remains
    assertThat(wordTranslationRepository.count()).isEqualTo(1); // Only shared translation remains
    assertThat(wordProgressRepository.count()).isEqualTo(1); // Only shared progress remains

    // SharedWord should still be in chapter2
    assertThat(chapterWordRepository.findByWordId(sharedWordId)).hasSize(1);
  }

  @Test
  void testDeleteChapterWithWords_WordInThreeChapters_ShouldKeepWordAfterDeletingTwo() {
    // Given: Word is in THREE chapters
    Deck deck = createTestDeck();
    Chapter chapter1 = createTestChapter(deck, "Chapter 1", 1);
    Chapter chapter2 = createTestChapter(deck, "Chapter 2", 2);
    Chapter chapter3 = createTestChapter(deck, "Chapter 3", 3);

    Word multiChapterWord = createTestWord(deck, "MultiChapter");

    createTestChapterWord(chapter1, multiChapterWord);
    createTestChapterWord(chapter2, multiChapterWord);
    createTestChapterWord(chapter3, multiChapterWord);

    createTestTranslation(multiChapterWord, "Translation");

    Long wordId = multiChapterWord.getId();

    // When: Delete chapter1 with words
    chapterService.deleteWithWords(chapter1.getId(), mockAuthentication);

    // Then: Word still exists (in chapter2 and chapter3)
    assertThat(wordRepository.findById(wordId)).isPresent();
    assertThat(chapterWordRepository.findByWordId(wordId)).hasSize(2);

    // When: Delete chapter2 with words
    chapterService.deleteWithWords(chapter2.getId(), mockAuthentication);

    // Then: Word still exists (in chapter3)
    assertThat(wordRepository.findById(wordId)).isPresent();
    assertThat(chapterWordRepository.findByWordId(wordId)).hasSize(1);

    // When: Delete chapter3 with words
    chapterService.deleteWithWords(chapter3.getId(), mockAuthentication);

    // Then: Now the word is deleted (not in any chapter anymore)
    assertThat(wordRepository.findById(wordId)).isEmpty();
    assertThat(chapterWordRepository.findByWordId(wordId)).isEmpty();
    assertThat(wordTranslationRepository.count()).isZero();
  }

  @Test
  void testDeleteChapterWithWords_EmptyChapter_ShouldSucceed() {
    // Given: Chapter without any words
    Deck deck = createTestDeck();
    Chapter chapter = createTestChapter(deck, "Empty Chapter", 1);
    Long chapterId = chapter.getId();

    // When: Delete chapter with words
    chapterService.deleteWithWords(chapterId, mockAuthentication);

    // Then: Chapter is deleted
    assertThat(chapterRepository.findById(chapterId)).isEmpty();
  }

  private WordForm createTestForm(Word word, String form, String formType) {
    return wordFormRepository.save(WordForm.builder()
        .word(word)
        .formValue(form)
        .formType(formType)
        .build());
  }
}
