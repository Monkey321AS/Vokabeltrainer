package com.aschmid.vocabtrainer.deck;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeckService {

  private final DeckRepository deckRepository;
  private final DeckMapper deckMapper;
  private final DeckUserPermissionRepository deckUserPermissionRepository;
  private final DeckUserPermissionMapper deckUserPermissionMapper;

  public Long save(DeckRequest request) {
    Deck deck = deckMapper.toDeck(request);
    return deckRepository.save(deck).getId();
  }

  public Long addUserPermission(DeckUserPermissionRequest request) {
    DeckUserPermission deckUserPermission = deckUserPermissionMapper.toDeckUserPermission(request);
    return deckUserPermissionRepository.save(deckUserPermission).getId();
  }
}
