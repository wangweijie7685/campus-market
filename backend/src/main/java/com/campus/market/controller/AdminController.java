package com.campus.market.controller;

import com.campus.market.annotation.OpLog;
import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.Item;
import com.campus.market.entity.OperationLog;
import com.campus.market.entity.User;
import com.campus.market.repository.ItemRepository;
import com.campus.market.repository.OperationLogRepository;
import com.campus.market.repository.UserRepository;
import com.campus.market.security.AuthContext;
import com.campus.market.service.DashboardService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository userRepo;
    private final ItemRepository itemRepo;
    private final OperationLogRepository logRepo;
    private final DashboardService dashboardService;
    private final AuthContext auth;

    public AdminController(UserRepository userRepo, ItemRepository itemRepo,
                           OperationLogRepository logRepo, DashboardService dashboardService,
                           AuthContext auth) {
        this.userRepo = userRepo;
        this.itemRepo = itemRepo;
        this.logRepo = logRepo;
        this.dashboardService = dashboardService;
        this.auth = auth;
    }

    @GetMapping("/users")
    public ApiResponse<?> users() {
        if (!auth.isAdmin()) return ApiResponse.fail("需要管理员权限");
        List<User> users = userRepo.findAll();
        return ApiResponse.ok(users.stream().map(u -> Map.of(
                "id", u.getId(), "username", u.getUsername(), "nickname", u.getNickname(),
                "role", u.getRole(), "status", u.getStatus())));
    }

    /** 数据看板：一次性返回指标卡 + 各图表数据 */
    @GetMapping("/dashboard")
    public ApiResponse<?> dashboard() {
        if (!auth.isAdmin()) return ApiResponse.fail("需要管理员权限");
        return ApiResponse.ok(dashboardService.overview());
    }

    /** 操作日志分页查询（AOP 自动写入的 operation_logs 表） */
    @GetMapping("/logs")
    public ApiResponse<?> logs(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size) {
        if (!auth.isAdmin()) return ApiResponse.fail("需要管理员权限");
        PageRequest pr = PageRequest.of(Math.max(page, 0), Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "createTime").and(Sort.by(Sort.Direction.DESC, "id")));
        Page<OperationLog> p = logRepo.findAll(pr);
        return ApiResponse.ok(Map.of("list", p.getContent(), "total", p.getTotalElements()));
    }

    /** 导出商品清单 CSV（带 UTF-8 BOM，Excel 打开不乱码） */
    @GetMapping("/export/items")
    @OpLog(module = "系统", action = "导出商品CSV")
    public void exportItems(HttpServletResponse resp) throws IOException {
        if (!auth.isAdmin()) {
            resp.setStatus(403);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"code\":1,\"message\":\"需要管理员权限\",\"data\":null}");
            return;
        }
        resp.setContentType("text/csv;charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"items.csv\"");
        PrintWriter w = resp.getWriter();
        w.print('\uFEFF');
        w.println("ID,标题,分类,成色,价格,发布人,状态,发布时间");
        List<Item> all = itemRepo.findAll(Sort.by(Sort.Direction.DESC, "createTime"));
        for (Item i : all) {
            w.println(String.join(",",
                    csv(String.valueOf(i.getId())), csv(i.getTitle()), csv(i.getCategoryName()),
                    csv(i.getCondition()), csv(i.getPrice() == null ? "" : i.getPrice().toPlainString()),
                    csv(i.getSellerName()), csv(i.getStatus()),
                    csv(i.getCreateTime() == null ? "" : i.getCreateTime().toString())));
        }
        w.flush();
    }

    private String csv(String v) {
        if (v == null) return "\"\"";
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
