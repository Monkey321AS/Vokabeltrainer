package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserWordService {

  private final UserWordRepository userWordRepository;
  private final UserWordMapper userWordMapper;
  private final UserWordFormRepository userWordFormRepository;
  private final UserWordFormMapper userWordFormMapper;
  private final UserWordTranslationRepository userWordTranslationRepository;
  private final UserWordTranslationMapper userWordTranslationMapper;
  private final UserWordProgressRepository userWordProgressRepository;
  private final UserWordProgressMapper userWordProgressMapper;

  public Long save(UserWordRequest request, Authentication connectedUser) {
    User user = ((User) connectedUser.getPrincipal());
    UserWord userWord = userWordMapper.toUserWord(request);
    userWord.setUser(user);
    return userWordRepository.save(userWord).getId();
  }

  public Long saveForm(UserWordFormRequest request) {
    UserWordForm userWordForm = userWordFormMapper.toUserWordForm(request);
    return userWordFormRepository.save(userWordForm).getId();
  }

  public Long saveTranslation(UserWordTranslationRequest request) {
    UserWordTranslation userWordTranslation = userWordTranslationMapper.toUserWordTranslation(request);
    return userWordTranslationRepository.save(userWordTranslation).getId();
  }

  public Long saveProgress(UserWordProgressRequest request) {
    UserWordProgress userWordProgress = userWordProgressMapper.toUserWordProgress(request);
    return userWordProgressRepository.save(userWordProgress).getId();
  }
}
