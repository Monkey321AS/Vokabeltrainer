package com.aschmid.vocabtrainer.word.translation;

import com.aschmid.vocabtrainer.word.translation.dto.WordTranslationMapper;
import com.aschmid.vocabtrainer.word.translation.dto.WordTranslationResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WordTranslationService {

  private final WordTranslationRepository wordTranslationRepository;
  private final WordTranslationMapper wordTranslationMapper;

  @Transactional(readOnly = true)
  public List<WordTranslationResponseDto> getAllTranslationsByWordId(Long wordId) {
    List<WordTranslation> translations = wordTranslationRepository.findByWordId(wordId);
    return translations.stream()
        .map(wordTranslationMapper::toWordTranslationResponse)
        .toList();
  }
}

