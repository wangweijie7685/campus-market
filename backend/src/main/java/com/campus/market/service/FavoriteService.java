package com.campus.market.service;

import com.campus.market.entity.Favorite;
import com.campus.market.entity.Item;
import com.campus.market.exception.BusinessException;
import com.campus.market.repository.FavoriteRepository;
import com.campus.market.repository.ItemRepository;
import com.campus.market.security.AuthContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** 商品收藏：POST 一次=收藏，再 POST 一次=取消收藏（toggle 开关式） */
@Service
public class FavoriteService {
    private final FavoriteRepository repo;
    private final ItemRepository itemRepo;
    private final AuthContext auth;
    public FavoriteService(FavoriteRepository repo, ItemRepository itemRepo, AuthContext auth) {
        this.repo = repo; this.itemRepo = itemRepo; this.auth = auth;
    }

    @Transactional
    public Map<String, Object> toggle(Long itemId) {
        itemRepo.findById(itemId).orElseThrow(() -> new BusinessException("商品不存在"));
        Long uid = auth.userId();
        Optional<Favorite> exist = repo.findByUserIdAndItemId(uid, itemId);
        if (exist.isPresent()) {
            repo.delete(exist.get());
            return Map.of("favorited", false);
        }
        Favorite f = new Favorite();
        f.setUserId(uid);
        f.setItemId(itemId);
        repo.save(f);
        return Map.of("favorited", true);
    }

    /** 当前用户收藏的商品 ID 列表（前端用来点亮小星星） */
    public List<Long> myIds() {
        return repo.findByUserIdOrderByCreateTimeDesc(auth.userId()).stream().map(Favorite::getItemId).toList();
    }

    /** 当前用户收藏的商品（按收藏时间倒序） */
    public List<Item> myItems() {
        List<Long> ids = repo.findByUserIdOrderByCreateTimeDesc(auth.userId()).stream().map(Favorite::getItemId).toList();
        if (ids.isEmpty()) return List.of();
        Map<Long, Item> itemMap = itemRepo.findAllById(ids).stream().collect(Collectors.toMap(Item::getId, x -> x));
        List<Item> out = new ArrayList<>();
        for (Long id : ids) {
            Item it = itemMap.get(id);
            if (it != null) out.add(it);
        }
        return out;
    }
}
