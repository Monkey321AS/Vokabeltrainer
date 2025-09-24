package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.user.User;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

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

  public UserWordResponse getById(Long id) {
    return userWordRepository.findById(id)
        .map(userWordMapper::toUserWordResponse)
        .orElseThrow(() -> new EntityNotFoundException("UserWord not found with id: " + id));
  }

  public PageResponse<UserWordResponse> findAllUserWordsByUser(int page, int size, Authentication connectedUser) {
    User user = ((User) connectedUser.getPrincipal());
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
    Page<UserWord> userWordsPage = userWordRepository.findByUserId(pageable, user.getId());
    List<UserWordResponse> userWordResponse = userWordsPage.stream().map(userWordMapper::toUserWordResponse).toList();
    return new PageResponse<>(userWordResponse, userWordsPage.getNumber(), userWordsPage.getSize(),
        userWordsPage.getTotalElements(), userWordsPage.getTotalPages(), userWordsPage.isFirst(),
        userWordsPage.isLast());
  }
}
