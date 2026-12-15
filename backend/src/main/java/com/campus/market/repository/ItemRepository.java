package com.campus.market.repository;

import com.campus.market.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 商品数据访问层。
 *
 * 搜索的核心思路（看不懂 JPQL 的先看这里）：
 *   页面上有一堆筛选框（关键字、分类、状态……），用户可能只填其中几个。
 *   如果为每种组合都写一条 SQL，2×2×2×2 = 16 条，根本写不过来。
 *   所以这里只写一条"万能 SQL"，每个条件都写成：
 *
 *       (参数为空  or  字段匹配参数)
 *
 *   参数为空 → 前半句成立 → 这个条件被跳过（等于没这个筛选）；
 *   参数有值 → 前半句不成立 → 必须字段匹配才会被查出来。
 *   这样一条语句就支持"只搜关键字""只按分类筛""关键字+分类+状态组合"等所有情况。
 */
public interface ItemRepository extends JpaRepository<Item, Long> {

    /**
     * 动态搜索商品（搜索框、分类、状态、指定卖家四种条件的任意组合）。
     *
     * @param keyword    关键字，匹配标题或描述；空字符串/null 表示不筛选
     * @param categoryId 分类 ID；null 表示不筛选
     * @param status     商品状态；空字符串/null 表示不筛选
     * @param sellerId   卖家 ID；null 表示不筛选（个人中心"我发布的"会传）
     * @param pageable   分页信息（第几页、每页几条、按什么排序）
     * @return 符合条件的商品，分页返回
     */
    @Query("select i from Item i where " +
           // 条件1 关键字：标题或描述包含关键字；关键字为空则整个条件跳过
           "(:keyword is null or :keyword = '' or " +
           " i.title like concat('%', :keyword, '%') or " +
           " i.description like concat('%', :keyword, '%')) " +
           // 条件2 分类：categoryId 为 null 就跳过，有值就只查该分类
           "and (:categoryId is null or i.categoryId = :categoryId) " +
           // 条件3 状态：status 为空就跳过，有值就只查该状态
           "and (:status is null or :status = '' or i.status = :status) " +
           // 条件4 卖家：sellerId 为 null 就跳过，有值就只查这个人的商品
           "and (:sellerId is null or i.sellerId = :sellerId) " +
           // 结果按发布时间倒序，最新发布的排最前面
           "order by i.createTime desc")
    Page<Item> search(@Param("keyword") String keyword,
                      @Param("categoryId") Long categoryId,
                      @Param("status") String status,
                      @Param("sellerId") Long sellerId,
                      Pageable pageable);

    List<Item> findBySellerId(Long sellerId);

    long countByStatus(String status);

    long countBySellerId(Long sellerId);
}
