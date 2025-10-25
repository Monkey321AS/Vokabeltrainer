package com.aschmid.vocabtrainer.deck;

import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.deck.dto.DeckMapper;
import com.aschmid.vocabtrainer.deck.dto.DeckRequestDto;
import com.aschmid.vocabtrainer.deck.dto.DeckResponseDto;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermission;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermissionRepository;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionMapper;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionRequestDto;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeckService {

  private final DeckRepository deckRepository;
  private final DeckMapper deckMapper;
  private final DeckUserPermissionRepository deckUserPermissionRepository;
  private final DeckUserPermissionMapper deckUserPermissionMapper;

  public Long save(DeckRequestDto request) {
    Deck deck = deckMapper.toDeck(request);
    return deckRepository.save(deck).getId();
  }

  public DeckResponseDto getById(Long id) {
    Deck deck = deckRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + id));
    return deckMapper.toDeckResponse(deck);
  }

  public PageResponse<DeckResponseDto> findAllDecks(int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
    Page<Deck> decks = deckRepository.findAll(pageable);
    List<DeckResponseDto> deckResponsDtos = decks.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
    return new PageResponse<>(
        deckResponsDtos,
        decks.getNumber(),
        decks.getSize(),
        decks.getTotalElements(),
        decks.getTotalPages(),
        decks.isFirst(),
        decks.isLast()
    );
  }

  public List<DeckResponseDto> findDecksByUser(String userId) {
    List<Deck> decks = deckRepository.findByCreatedByOrderByCreatedDateDesc(userId);
    return decks.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
  }

  public List<DeckResponseDto> findSharedDecks() {
    List<Deck> decks = deckRepository.findByIsSharedTrueOrderByCreatedDateDesc();
    return decks.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
  }

  public List<DeckResponseDto> findDecksWithUserPermission(String userId) {
    List<Deck> decks = deckRepository.findDecksWithUserPermission(userId);
    return decks.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
  }

  public Long addUserPermission(DeckUserPermissionRequestDto request) {
    DeckUserPermission deckUserPermission = deckUserPermissionMapper.toDeckUserPermission(request);
    Deck deck = deckUserPermission.getDeck();
    if (deck != null && !deck.getIsShared()) {
      deck.setIsShared(true);
      deckRepository.save(deck);
    }
    return deckUserPermissionRepository.save(deckUserPermission).getId();
  }
}
