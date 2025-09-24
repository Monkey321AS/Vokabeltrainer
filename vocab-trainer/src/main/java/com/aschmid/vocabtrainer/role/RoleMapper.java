package com.aschmid.vocabtrainer.role;

import org.springframework.stereotype.Service;

@Service
public class RoleMapper {

  public Role toRole(RoleRequest request) {
    return Role.builder()
        .id(request.id())
        .name(request.name())
        .build();
  }
}
