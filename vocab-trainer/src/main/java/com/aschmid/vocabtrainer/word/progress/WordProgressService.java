package com.aschmid.vocabtrainer.word.progress;

import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import com.aschmid.vocabtrainer.word.progress.dto.*;
import com.aschmid.vocabtrainer.word.translation.WordTranslation;
import com.aschmid.vocabtrainer.word.translation.WordTranslationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WordProgressService {

  private final WordProgressRepository wordProgressRepository;
  private final WordRepository wordRepository;
  private final WordTranslationRepository wordTranslationRepository;

  /**
   * Returns the count of words that are due for review (nextReviewDue <= today)
   */
  @Transactional(readOnly = true)
  public ReviewCountDto getDueWordsCount(Authentication authentication) {
    String userId = extractUserId(authentication);
    LocalDate today = LocalDate.now();

    List<WordProgress> dueWords = wordProgressRepository
        .findByUserIdAndNextReviewDueLessThanEqual(userId, today);

    return ReviewCountDto.builder()
        .count((long) dueWords.size())
        .build();
  }

  /**
   * Extracts the user ID from the JWT token
   */
  private String extractUserId(Authentication authentication) {
    Jwt jwt = (Jwt) authentication.getPrincipal();
    return jwt.getSubject();
  }

  /**
   * Returns the count of available words for different learning modes in a deck
   */
  @Transactional(readOnly = true)
  public AvailableWordsCountDto getAvailableWordsCount(Long deckId, Authentication authentication) {
    String userId = extractUserId(authentication);
    LocalDate today = LocalDate.now();

    long newWordsCount = wordProgressRepository.countNewWordsByDeck(userId, deckId);
    long dueWordsCount = wordProgressRepository.countDueWordsByDeck(userId, deckId, today);
    long totalWordsCount = wordProgressRepository.countAllWordsByDeck(userId, deckId);

    return AvailableWordsCountDto.builder()
        .newWordsCount(newWordsCount)
        .dueWordsCount(dueWordsCount)
        .totalWordsCount(totalWordsCount)
        .build();
  }

  /**
   * Returns the next new word from a deck (lastReviewed = null)
   */
  @Transactional(readOnly = true)
  public ReviewQuestionDto getNextNewWordFromDeck(Long deckId, Authentication authentication) {
    String userId = extractUserId(authentication);

    List<WordProgress> newWords = wordProgressRepository.findNewWordsByDeck(userId, deckId);

    if (newWords.isEmpty()) {
      throw new EntityNotFoundException("No new words in this deck");
    }

    return buildReviewQuestion(newWords.get(0));
  }

  /**
   * Helper method to build a ReviewQuestionDto from WordProgress
   */
  private ReviewQuestionDto buildReviewQuestion(WordProgress wordProgress) {
    Word word = wordRepository.findById(wordProgress.getWord().getId())
        .orElseThrow(() -> new EntityNotFoundException("Word not found"));

    List<WordTranslation> translations = wordTranslationRepository.findByWordId(word.getId());

    String queryProperty = determineQueryProperty(wordProgress.getEaseFactor());
    String queryValue = getQueryValue(word, queryProperty);

    return ReviewQuestionDto.builder()
        .wordId(word.getId())
        .queryProperty(queryProperty)
        .queryValue(queryValue)
        .translationCount(translations.size())
        .build();
  }

  /**
   * Determines which property to query based on the ease factor. Currently always returns "translation", but can be
   * extended.
   */
  private String determineQueryProperty(Double easeFactor) {
    // For future implementation:
    // if (easeFactor > 3.0 && scriptForm != null) return "script";
    return "translation";
  }

  /**
   * Gets the value to display as the question based on the query property
   */
  private String getQueryValue(Word word, String queryProperty) {
    return switch (queryProperty) {
      case "script" -> word.getScriptForm() != null ? word.getScriptForm() : word.getBaseForm();
      case "translation" -> word.getBaseForm();
      default -> word.getBaseForm();
    };
  }

  /**
   * Returns the next due word from a specific deck
   */
  @Transactional(readOnly = true)
  public ReviewQuestionDto getNextDueWordFromDeck(Long deckId, Authentication authentication) {
    String userId = extractUserId(authentication);
    LocalDate today = LocalDate.now();

    List<WordProgress> dueWords = wordProgressRepository.findDueWordsByDeck(userId, deckId, today);

    if (dueWords.isEmpty()) {
      throw new EntityNotFoundException("No words due for review in this deck");
    }

    return buildReviewQuestion(dueWords.get(0));
  }

  /**
   * Returns the next due word from a specific chapter
   */
  @Transactional(readOnly = true)
  public ReviewQuestionDto getNextDueWordFromChapter(Long chapterId, Authentication authentication) {
    String userId = extractUserId(authentication);
    LocalDate today = LocalDate.now();

    List<WordProgress> dueWords = wordProgressRepository.findDueWordsByChapter(userId, chapterId, today);

    if (dueWords.isEmpty()) {
      throw new EntityNotFoundException("No words due for review in this chapter");
    }

    return buildReviewQuestion(dueWords.get(0));
  }

  /**
   * Returns the next word due for review. Currently queries the translation, but can be extended to query other
   * properties based on ease factor.
   */
  @Transactional(readOnly = true)
  public ReviewQuestionDto getNextReviewWord(Authentication authentication) {
    String userId = extractUserId(authentication);
    LocalDate today = LocalDate.now();

    List<WordProgress> dueWords = wordProgressRepository
        .findDueWordsForUser(userId, today);

    if (dueWords.isEmpty()) {
      throw new EntityNotFoundException("No words due for review");
    }

    return buildReviewQuestion(dueWords.get(0));
  }

  /**
   * Submits and validates the user's answer to a review question. Updates the WordProgress based on correctness.
   */
  @Transactional
  public ReviewAnswerResponseDto submitReviewAnswer(
      ReviewAnswerRequestDto request,
      Authentication authentication) {
    String userId = extractUserId(authentication);

    // Get WordProgress
    WordProgress wordProgress = wordProgressRepository
        .findByWordIdAndUserId(request.getWordId(), userId)
        .orElseThrow(() -> new EntityNotFoundException("Word progress not found"));

    // Get Word
    Word word = wordRepository.findById(request.getWordId())
        .orElseThrow(() -> new EntityNotFoundException("Word not found"));

    // Get correct answers based on queryProperty
    List<String> correctAnswers = getCorrectAnswers(word, request.getQueryProperty());

    // Validate user answers
    List<ReviewAnswerResponseDto.AnswerResult> results =
        validateAnswers(request.getAnswers(), correctAnswers);

    // Check if all answers are correct
    boolean allCorrect = results.stream().allMatch(ReviewAnswerResponseDto.AnswerResult::getCorrect);

    // Update WordProgress
    updateWordProgress(wordProgress, allCorrect);

    // Build response
    return ReviewAnswerResponseDto.builder()
        .allCorrect(allCorrect)
        .results(results)
        .correctAnswers(allCorrect ? null : correctAnswers)
        .newIntervalDays(wordProgress.getIntervalDays())
        .build();
  }

  /**
   * Gets the correct answers based on the query property
   */
  private List<String> getCorrectAnswers(Word word, String queryProperty) {
    return switch (queryProperty) {
      case "translation" -> wordTranslationRepository.findByWordId(word.getId())
          .stream()
          .map(WordTranslation::getTranslation)
          .toList();
      case "script" -> List.of(word.getScriptForm() != null ? word.getScriptForm() : word.getBaseForm());
      default -> List.of(word.getBaseForm());
    };
  }

  /**
   * Validates user answers against correct answers
   */
  private List<ReviewAnswerResponseDto.AnswerResult> validateAnswers(
      List<String> userAnswers, List<String> correctAnswers) {

    List<ReviewAnswerResponseDto.AnswerResult> results = new java.util.ArrayList<>();

    // Normalize correct answers for comparison (trim and lowercase)
    List<String> normalizedCorrect = correctAnswers.stream()
        .map(String::trim)
        .map(String::toLowerCase)
        .toList();

    for (int i = 0; i < userAnswers.size(); i++) {
      String userAnswer = userAnswers.get(i);
      String normalizedUserAnswer = userAnswer.trim().toLowerCase();

      boolean isCorrect = normalizedCorrect.contains(normalizedUserAnswer);

      results.add(ReviewAnswerResponseDto.AnswerResult.builder()
          .userAnswer(userAnswer)
          .correct(isCorrect)
          .correctAnswer(isCorrect ? null : (i < correctAnswers.size() ? correctAnswers.get(i) : correctAnswers.get(0)))
          .build());
    }

    return results;
  }

  /**
   * Updates WordProgress based on answer correctness. If correct: doubles interval, updates next review date If
   * incorrect: resets interval to 1, sets next review to tomorrow
   */
  private void updateWordProgress(WordProgress wordProgress, boolean allCorrect) {
    LocalDate today = LocalDate.now();

    if (allCorrect) {
      // Double the interval
      int newInterval = wordProgress.getIntervalDays() * 2;
      wordProgress.setLastReviewed(today);
      wordProgress.setNextReviewDue(today.plusDays(wordProgress.getIntervalDays()));
      wordProgress.setIntervalDays(newInterval);
      wordProgress.setRepetitions(wordProgress.getRepetitions() + 1);
    } else {
      // Reset to beginning
      wordProgress.setIntervalDays(1);
      wordProgress.setLastReviewed(today);
      wordProgress.setNextReviewDue(today.plusDays(1));
      wordProgress.setRepetitions(wordProgress.getRepetitions() + 1);
    }

    wordProgressRepository.save(wordProgress);
  }

  /**
   * Returns any word from a deck for practice (regardless of review status) Excludes words that have already been seen
   * in this practice session
   */
  @Transactional(readOnly = true)
  public ReviewQuestionDto getNextWordForPractice(Long deckId, List<Long> excludeWordIds,
      Authentication authentication) {
    String userId = extractUserId(authentication);

    List<WordProgress> allWords = wordProgressRepository.findAllWordsByDeck(userId, deckId);

    if (allWords.isEmpty()) {
      throw new EntityNotFoundException("No words available for practice in this deck");
    }

    // Filter out excluded words
    List<WordProgress> availableWords = allWords;
    if (excludeWordIds != null && !excludeWordIds.isEmpty()) {
      availableWords = allWords.stream()
          .filter(wp -> !excludeWordIds.contains(wp.getWord().getId()))
          .toList();
    }

    if (availableWords.isEmpty()) {
      throw new EntityNotFoundException("No more words available for practice in this deck");
    }

    // Prioritize words never reviewed (null lastReviewed), then by creation date
    return buildReviewQuestion(availableWords.get(0));
  }

  /**
   * Submits review answer for practice mode - does NOT update intervals. Only sets nextReviewDue to tomorrow for
   * tracking.
   */
  @Transactional
  public ReviewAnswerResponseDto submitPracticeAnswer(
      ReviewAnswerRequestDto request,
      Authentication authentication) {
    String userId = extractUserId(authentication);

    // Get WordProgress
    WordProgress wordProgress = wordProgressRepository
        .findByWordIdAndUserId(request.getWordId(), userId)
        .orElseThrow(() -> new EntityNotFoundException("Word progress not found"));

    // Get Word
    Word word = wordRepository.findById(request.getWordId())
        .orElseThrow(() -> new EntityNotFoundException("Word not found"));

    // Get correct answers based on queryProperty
    List<String> correctAnswers = getCorrectAnswers(word, request.getQueryProperty());

    // Validate user answers
    List<ReviewAnswerResponseDto.AnswerResult> results =
        validateAnswers(request.getAnswers(), correctAnswers);

    // Check if all answers are correct
    boolean allCorrect = results.stream().allMatch(ReviewAnswerResponseDto.AnswerResult::getCorrect);

    // Update WordProgress for practice (no interval change)
    updateWordProgressForPractice(wordProgress);

    // Build response
    return ReviewAnswerResponseDto.builder()
        .allCorrect(allCorrect)
        .results(results)
        .correctAnswers(allCorrect ? null : correctAnswers)
        .newIntervalDays(wordProgress.getIntervalDays())
        .build();
  }

  /**
   * Updates WordProgress for practice mode - sets nextReviewDue to next interval without changing the interval or
   * resetting progress.
   */
  private void updateWordProgressForPractice(WordProgress wordProgress) {
    LocalDate today = LocalDate.now();

    // Only update lastReviewed and set nextReviewDue to tomorrow
    // Keep interval and repetitions unchanged
    wordProgress.setLastReviewed(today);
    wordProgress.setNextReviewDue(today.plusDays(wordProgress.getIntervalDays()));

    wordProgressRepository.save(wordProgress);
  }
}

