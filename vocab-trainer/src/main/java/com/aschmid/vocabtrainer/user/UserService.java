package com.aschmid.vocabtrainer.user;

import com.aschmid.vocabtrainer.user.dto.UserMapper;
import com.aschmid.vocabtrainer.user.dto.UserRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;

  public Long save(UserRequestDto request) {
    User user = userMapper.toUser(request);
    return userRepository.save(user).getId();
  }
}
