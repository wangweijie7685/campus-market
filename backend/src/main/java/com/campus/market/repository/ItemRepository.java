package com.campus.market.repository;
import com.campus.market.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    @Query("select i from Item i where " +
           "(:keyword is null or :keyword = '' or i.title like concat('%',:keyword,'%') or i.description like concat('%',:keyword,'%')) " +
           "and (:categoryId is null or i.categoryId = :categoryId) " +
           "and (:status is null or :status = '' or i.status = :status) " +
           "and (:sellerId is null or i.sellerId = :sellerId) " +
           "order by i.createTime desc")
    Page<Item> search(@Param("keyword") String keyword, @Param("categoryId") Long categoryId,
                      @Param("status") String status, @Param("sellerId") Long sellerId, Pageable pageable);

    List<Item> findBySellerId(Long sellerId);
    long countByStatus(String status);
    long countBySellerId(Long sellerId);
}
