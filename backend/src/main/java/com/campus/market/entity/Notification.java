package com.campus.market.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** 站内通知：预约、订单状态变更、留言、审核结果都会给相关用户推一条 */
@Entity
@Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(length = 20)
    private String type;          // ORDER / COMMENT / AUDIT / SYSTEM
    @Column(nullable = false, length = 100)
    private String title;
    @Column(length = 500)
    private String content;
    @Column(name = "read_flag", nullable = false)
    private Boolean readFlag = false;
    @Column(name = "create_time")
    private LocalDateTime createTime = LocalDateTime.now();

    public Notification() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Boolean getReadFlag() { return readFlag; }
    public void setReadFlag(Boolean readFlag) { this.readFlag = readFlag; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
