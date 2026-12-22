package com.campus.market.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** 商品留言（评论）：详情页里同学间的讨论 */
@Entity
@Table(name = "item_comments")
public class ItemComment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "item_id", nullable = false)
    private Long itemId;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(length = 50)
    private String username;
    @Column(length = 50)
    private String nickname;
    @Column(nullable = false, length = 500)
    private String content;
    @Column(name = "create_time")
    private LocalDateTime createTime = LocalDateTime.now();

    public ItemComment() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
