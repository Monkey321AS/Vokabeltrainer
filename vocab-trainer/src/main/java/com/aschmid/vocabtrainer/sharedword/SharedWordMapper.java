package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.common.PartOfSpeech;
import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SharedWordMapper {

  private final DeckRepository deckRepository;

  public SharedWord toSharedWord(SharedWordRequest request) {
    SharedWord.SharedWordBuilder<?, ?> builder = SharedWord.builder()
        .id(request.id())
        .baseForm(request.baseForm())
        .scriptForm(request.scriptForm())
        .transliteration(request.transliteration())
        .partOfSpeech(parsePartOfSpeech(request.partOfSpeech()))
        .notes(request.notes());

    if (request.deckId() != null) {
      Deck deck = deckRepository.findById(request.deckId())
          .orElseThrow(() -> new IllegalArgumentException("Deck not found with id: " + request.deckId()));
      builder.deck(deck);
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
}
