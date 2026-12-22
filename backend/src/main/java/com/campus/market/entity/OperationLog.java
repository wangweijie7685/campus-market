package com.campus.market.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** 操作日志：由 AOP 切面在标注了 @OpLog 的方法执行后自动写入 */
@Entity
@Table(name = "operation_logs")
public class OperationLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 50)
    private String username;
    @Column(length = 50)
    private String module;
    @Column(length = 50)
    private String action;
    @Column(length = 500)
    private String detail;
    @Column(length = 64)
    private String ip;
    @Column(name = "cost_ms")
    private Long costMs;
    @Column(nullable = false)
    private Boolean success = true;
    @Column(name = "create_time")
    private LocalDateTime createTime = LocalDateTime.now();

    public OperationLog() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public Long getCostMs() { return costMs; }
    public void setCostMs(Long costMs) { this.costMs = costMs; }
    public Boolean getSuccess() { return success; }
    public void setSuccess(Boolean success) { this.success = success; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
