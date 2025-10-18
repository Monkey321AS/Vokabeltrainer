package com.aschmid.vocabtrainer.role.dto;

import com.aschmid.vocabtrainer.role.Role;
import org.springframework.stereotype.Service;

@Service
public class RoleMapper {

  public Role toRole(RoleRequestDto request) {
    return Role.builder()
        .id(request.id())
        .name(request.name())
        .build();
  }
}
