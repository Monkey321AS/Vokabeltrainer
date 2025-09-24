package com.aschmid.vocabtrainer.sharedword;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SharedWordService {

  private final SharedWordRepository sharedWordRepository;
  private final SharedWordMapper sharedWordMapper;
  private final SharedWordFormRepository sharedWordFormRepository;
  private final SharedWordFormMapper sharedWordFormMapper;
  private final SharedWordTranslationRepository sharedWordTranslationRepository;
  private final SharedWordTranslationMapper sharedWordTranslationMapper;
  private final SharedWordProgressRepository sharedWordProgressRepository;
  private final SharedWordProgressMapper sharedWordProgressMapper;

  public Long save(SharedWordRequest request) {
    SharedWord sharedWord = sharedWordMapper.toSharedWord(request);
    return sharedWordRepository.save(sharedWord).getId();
  }

  public Long saveForm(SharedWordFormRequest request) {
    SharedWordForm sharedWordForm = sharedWordFormMapper.toSharedWordForm(request);
    return sharedWordFormRepository.save(sharedWordForm).getId();
  }

  public Long saveTranslation(SharedWordTranslationRequest request) {
    SharedWordTranslation sharedWordTranslation = sharedWordTranslationMapper.toSharedWordTranslation(request);
    return sharedWordTranslationRepository.save(sharedWordTranslation).getId();
  }

  public Long saveProgress(SharedWordProgressRequest request) {
    SharedWordProgress sharedWordProgress = sharedWordProgressMapper.toSharedWordProgress(request);
    return sharedWordProgressRepository.save(sharedWordProgress).getId();
  }
}
