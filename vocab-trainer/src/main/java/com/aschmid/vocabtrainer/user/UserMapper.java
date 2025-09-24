package com.aschmid.vocabtrainer.user;

import org.springframework.stereotype.Service;

@Service
public class UserMapper {

  public User toUser(UserRequest request) {
    return User.builder()
        .id(request.id())
        .firstName(request.firstName())
        .lastName(request.lastName())
        .username(request.username())
        .dateOfBirth(request.dateOfBirth())
        .email(request.email())
        .password(request.password())
        .accountLocked(request.accountLocked() != null ? request.accountLocked() : false)
        .enabled(request.enabled() != null ? request.enabled() : true)
        .build();
  }
}
