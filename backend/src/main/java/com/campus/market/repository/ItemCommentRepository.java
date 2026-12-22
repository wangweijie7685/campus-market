package com.campus.market.repository;

import com.campus.market.entity.ItemComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemCommentRepository extends JpaRepository<ItemComment, Long> {
    List<ItemComment> findByItemIdOrderByCreateTimeDesc(Long itemId);
    long countByItemId(Long itemId);
}
