package com.aschmid.vocabtrainer.deck.userpermission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeckUserPermissionRepository extends JpaRepository<DeckUserPermission, Long> {

  List<DeckUserPermission> findByDeckId(Long deckId);

  List<DeckUserPermission> findByUserId(String userId);

  Optional<DeckUserPermission> findByDeckIdAndUserId(Long deckId, String userId);

  void deleteByDeckIdAndUserId(Long deckId, String userId);
}
