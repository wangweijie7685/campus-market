package com.campus.market.repository;

import com.campus.market.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserIdOrderByCreateTimeDesc(Long userId);
    Optional<Favorite> findByUserIdAndItemId(Long userId, Long itemId);
    long countByItemId(Long itemId);
}
