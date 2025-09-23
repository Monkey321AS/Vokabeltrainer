package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserWordService {

  private final UserWordMapper userWordMapper;

  public Long save(UserWordRequest request, Authentication connectedUser) {
    User user = ((User) connectedUser.getPrincipal());
    UserWord userWord = userWordMapper.toUserWord(request);
    return null;
  }
}
