package com.campus.market.service;

import com.campus.market.entity.Item;
import com.campus.market.entity.ItemComment;
import com.campus.market.entity.User;
import com.campus.market.exception.BusinessException;
import com.campus.market.repository.ItemCommentRepository;
import com.campus.market.repository.ItemRepository;
import com.campus.market.repository.UserRepository;
import com.campus.market.security.AuthContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** 商品留言/评论：留言后自动通知卖家 */
@Service
public class CommentService {
    private final ItemCommentRepository repo;
    private final ItemRepository itemRepo;
    private final UserRepository userRepo;
    private final NotificationService notifications;
    private final AuthContext auth;
    public CommentService(ItemCommentRepository repo, ItemRepository itemRepo, UserRepository userRepo,
                          NotificationService notifications, AuthContext auth) {
        this.repo = repo; this.itemRepo = itemRepo; this.userRepo = userRepo;
        this.notifications = notifications; this.auth = auth;
    }

    public List<ItemComment> list(Long itemId) {
        return repo.findByItemIdOrderByCreateTimeDesc(itemId);
    }

    @Transactional
    public ItemComment add(Long itemId, String content) {
        if (content == null || content.isBlank()) throw new BusinessException("留言内容不能为空");
        String text = content.trim();
        if (text.length() > 200) throw new BusinessException("留言最多 200 字");
        Item item = itemRepo.findById(itemId).orElseThrow(() -> new BusinessException("商品不存在"));
        String nickname = userRepo.findById(auth.userId()).map(User::getNickname).orElse(auth.username());

        ItemComment c = new ItemComment();
        c.setItemId(itemId);
        c.setUserId(auth.userId());
        c.setUsername(auth.username());
        c.setNickname(nickname);
        c.setContent(text);
        repo.save(c);

        if (!item.getSellerId().equals(auth.userId())) {
            String brief = text.length() > 50 ? text.substring(0, 50) + "…" : text;
            notifications.send(item.getSellerId(), "COMMENT", "新留言提醒",
                    nickname + " 在「" + item.getTitle() + "」下留言：" + brief);
        }
        return c;
    }
}
