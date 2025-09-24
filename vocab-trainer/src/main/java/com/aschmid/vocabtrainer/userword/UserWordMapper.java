package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.PartOfSpeech;
import org.springframework.stereotype.Service;

@Service
public class UserWordMapper {

  public UserWord toUserWord(UserWordRequest request) {
    return UserWord.builder()
        .id(request.id())
        .baseForm(request.baseForm())
        .scriptForm(request.scriptForm())
        .transliteration(request.transliteration())
        .partOfSpeech(parsePartOfSpeech(request.partOfSpeech()))
        .notes(request.notes())
        .build();
  }

  private PartOfSpeech parsePartOfSpeech(String partOfSpeech) {
    if (partOfSpeech == null || partOfSpeech.trim().isEmpty()) {
      return PartOfSpeech.STANDARD;
    }

    try {
      return PartOfSpeech.valueOf(partOfSpeech.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      // Fallback: Try to map common English variations
      String normalized = partOfSpeech.trim().toLowerCase();
      return switch (normalized) {
        case "noun" -> PartOfSpeech.NOUN;
        case "verb" -> PartOfSpeech.VERB;
        case "adjective" -> PartOfSpeech.ADJECTIVE;
        case "adverb" -> PartOfSpeech.ADVERB;
        case "pronoun" -> PartOfSpeech.PRONOUN;
        case "preposition" -> PartOfSpeech.PREPOSITION;
        case "conjunction" -> PartOfSpeech.CONJUNCTION;
        case "interjection" -> PartOfSpeech.INTERJECTION;
        case "article" -> PartOfSpeech.ARTICLE;
        case "particle" -> PartOfSpeech.PARTICLE;
        case "standard" -> PartOfSpeech.STANDARD;
        default -> PartOfSpeech.OTHER;
      };
    }
  }

  public UserWordResponse toUserWordResponse(UserWord userWord) {
    return UserWordResponse.builder()
        .id(userWord.getId())
        .baseForm(userWord.getBaseForm())
        .scriptForm(userWord.getScriptForm())
        .transliteration(userWord.getTransliteration())
        .partOfSpeech(userWord.getPartOfSpeech().name())
        .notes(userWord.getNotes())
        .build();
  }
}
