package com.aschmid.vocabtrainer.common;

import lombok.Getter;

/**
 * Enumeration of parts of speech (grammatical categories).
 */
@Getter
public enum PartOfSpeech {
  NOUN("Noun"),
  VERB("Verb"),
  ADJECTIVE("Adjective"),
  ADVERB("Adverb"),
  PRONOUN("Pronoun"),
  ARTICLE("Article"),
  PREPOSITION("Preposition"),
  CONJUNCTION("Conjunction"),
  INTERJECTION("Interjection"),
  NUMERAL("Numeral"),
  PARTICLE("Particle"),
  OTHER("Other");

  private final String displayName;

  PartOfSpeech(String displayName) {
    this.displayName = displayName;
  }

}
