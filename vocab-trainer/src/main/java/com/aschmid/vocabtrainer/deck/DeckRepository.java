package com.aschmid.vocabtrainer.deck;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeckRepository extends JpaRepository<Deck, Long> {

  List<Deck> findByCreatedByOrderByCreatedDateDesc(String userId);

  List<Deck> findByIsSharedTrueOrderByCreatedDateDesc();

  @Query("SELECT d FROM Deck d JOIN DeckUserPermission dup ON d.id = dup.deck.id WHERE dup.userId = :userId")
  List<Deck> findDecksWithUserPermission(@Param("userId") String userId);

  List<Deck> findByIsSharedTrueAndTitleContainingIgnoreCaseOrderByCreatedDateDesc(String titleFragment);

  Page<Deck> findByIsSharedTrue(Pageable pageable);

  Page<Deck> findByIsSharedTrueAndTitleContainingIgnoreCase(String titleFragment, Pageable pageable);
}
