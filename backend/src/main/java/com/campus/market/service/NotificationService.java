package com.campus.market.service;

import com.campus.market.entity.Notification;
import com.campus.market.exception.BusinessException;
import com.campus.market.repository.NotificationRepository;
import com.campus.market.security.AuthContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** 站内通知：预约、订单状态变更、留言、审核结果都会给相关用户推一条 */
@Service
public class NotificationService {
    private final NotificationRepository repo;
    private final AuthContext auth;
    public NotificationService(NotificationRepository repo, AuthContext auth) {
        this.repo = repo; this.auth = auth;
    }

    /** 给某个用户推一条站内通知（业务代码任何地方都可以调） */
    public void send(Long userId, String type, String title, String content) {
        if (userId == null) return;
        Notification n = new Notification();
        n.setUserId(userId);
        n.setType(type);
        n.setTitle(title);
        n.setContent(content);
        repo.save(n);
    }

    public List<Notification> myList() { return repo.findByUserIdOrderByCreateTimeDesc(auth.userId()); }

    public long unreadCount() { return repo.countByUserIdAndReadFlagFalse(auth.userId()); }

    @Transactional
    public void markRead(Long id) {
        Notification n = repo.findById(id).orElseThrow(() -> new BusinessException("通知不存在"));
        if (!n.getUserId().equals(auth.userId())) throw new BusinessException("无权操作该通知");
        n.setReadFlag(true);
        repo.save(n);
    }

    @Transactional
    public int markAllRead() { return repo.markAllRead(auth.userId()); }
}
