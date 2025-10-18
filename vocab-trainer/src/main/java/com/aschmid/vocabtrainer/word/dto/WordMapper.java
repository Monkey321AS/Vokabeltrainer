package com.aschmid.vocabtrainer.word.dto;

import com.aschmid.vocabtrainer.common.PartOfSpeech;
import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
import com.aschmid.vocabtrainer.word.Word;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WordMapper {

  private final DeckRepository deckRepository;

  public Word toWord(WordRequestDto request) {
    Word.WordBuilder<?, ?> builder = Word.builder()
        .baseForm(request.baseForm())
        .scriptForm(request.scriptForm())
        .transliteration(request.transliteration())
        .partOfSpeech(parsePartOfSpeech(request.partOfSpeech()))
        .notes(request.notes());

    if (request.deckId() != null) {
      Deck deck = deckRepository.findById(request.deckId())
          .orElseThrow(() -> new IllegalArgumentException("Deck not found with id: " + request.deckId()));
      builder.deck(deck);
    } else {
      throw new IllegalArgumentException("DeckId not provided");
    }

    return builder.build();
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

  public WordResponseDto toWordResponse(Word word) {
    return WordResponseDto.builder()
        .id(word.getId())
        .baseForm(word.getBaseForm())
        .scriptForm(word.getScriptForm())
        .transliteration(word.getTransliteration())
        .partOfSpeech(word.getPartOfSpeech().name())
        .notes(word.getNotes())
        .deckId(word.getDeck() != null ? word.getDeck().getId() : null)
        .build();
  }
}
