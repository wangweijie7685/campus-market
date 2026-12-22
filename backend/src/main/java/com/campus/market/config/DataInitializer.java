package com.campus.market.config;

import com.campus.market.entity.*;
import com.campus.market.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {
    private final UserRepository userRepo;
    private final CategoryRepository categoryRepo;
    private final ItemRepository itemRepo;
    private final OrderRepository orderRepo;
    private final FavoriteRepository favoriteRepo;
    private final ItemCommentRepository commentRepo;
    private final NotificationRepository notificationRepo;
    private final OperationLogRepository operationLogRepo;

    public DataInitializer(UserRepository userRepo, CategoryRepository categoryRepo,
                           ItemRepository itemRepo, OrderRepository orderRepo,
                           FavoriteRepository favoriteRepo, ItemCommentRepository commentRepo,
                           NotificationRepository notificationRepo, OperationLogRepository operationLogRepo) {
        this.userRepo = userRepo; this.categoryRepo = categoryRepo;
        this.itemRepo = itemRepo; this.orderRepo = orderRepo;
        this.favoriteRepo = favoriteRepo; this.commentRepo = commentRepo;
        this.notificationRepo = notificationRepo; this.operationLogRepo = operationLogRepo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        // 分类
        if (categoryRepo.count() == 0) {
            categoryRepo.saveAll(List.of(
                    new Category("教材书籍", 1),
                    new Category("数码外设", 2),
                    new Category("代步工具", 3),
                    new Category("宿舍生活", 4),
                    new Category("文体娱乐", 5)));
        }
        // 用户
        if (userRepo.count() == 0) {
            User admin = new User("admin01", "管理员", enc.encode("Test@1234"));
            admin.setRole("ADMIN");
            userRepo.save(admin);
            User root = new User("root01", "超级管理员", enc.encode("Test@1234"));
            root.setRole("ADMIN");
            userRepo.save(root);
            String[] names = {"张伟","李娜","王强","刘洋","陈静","赵敏","孙浩","周杰","吴婷","郑轩"};
            for (int i = 1; i <= 20; i++) {
                User u = new User(String.format("2024%03d", i), names[i % names.length], enc.encode("Test@1234"));
                userRepo.save(u);
            }
        }
        // 商品
        if (itemRepo.count() == 0) {
            List<Category> cats = categoryRepo.findAllByOrderBySortNoAscIdAsc();
            List<User> sellers = userRepo.findAll().stream().filter(u -> "STUDENT".equals(u.getRole())).toList();
            String[][] items = {
                    {"Java 程序设计教材（第3版）", "教材书籍", "35", "九成新", "教材笔记齐全，无破损，适合计算机专业大一新生"},
                    {"《数据结构与算法》教材", "教材书籍", "45", "八成新", "考研复习必备，内有少量划线笔记"},
                    {"高等数学上下册套装", "教材书籍", "28", "九成新", "两册合售，封面完好"},
                    {"机械键盘 Cherry 红轴", "数码外设", "180", "九成新", "自用半年，手感极佳，附原包装盒"},
                    {"罗技 M220 无线鼠标", "数码外设", "55", "八成新", "电池续航长，即插即用"},
                    {"iPad Air 保护壳+钢化膜", "数码外设", "30", "全新", "买错型号，全新未拆封"},
                    {"捷安特山地自行车", "代步工具", "680", "八成新", "校园通勤神器，刚做过保养"},
                    {"折叠电动车 48V", "代步工具", "1200", "九成新", "续航30公里，附充电器"},
                    {"小台灯 LED 护眼", "宿舍生活", "25", "九成新", "三档调光，宿舍学习适用"},
                    {"收纳箱 three件套", "宿舍生活", "20", "全新", "搬家闲置，三个一组"},
                    {"英语四级真题集", "教材书籍", "18", "八成新", "含近五年真题与解析"},
                    {"Source Unknown 蓝牙音箱", "数码外设", "120", "九成新", "音质清晰，户外可用"},
                    {"篮球 斯伯丁 74-604Y", "文体娱乐", "90", "八成新", "室内外通用，已打气"},
                    {"尤克里里 23寸", "文体娱乐", "150", "九成新", "附琴包与调音器"},
                    {"Linux 从入门到精通", "教材书籍", "32", "九成新", "运维方向必读，无笔记"},
                    {"显示器 27寸 1080P", "数码外设", "420", "八成新", "IPS 屏，色彩还原准确"},
                    {"宿舍小书桌", "宿舍生活", "60", "八成新", "实木桌面，可折叠"},
                    {"吉他 民谣 41寸", "文体娱乐", "280", "八成新", "初学入门，附背带"}
            };
            for (int k = 0; k < items.length; k++) {
                String[] data = items[k];
                Item it = new Item();
                it.setTitle(data[0]);
                Category c = cats.stream().filter(x -> x.getName().equals(data[1])).findFirst().orElse(cats.get(0));
                it.setCategoryId(c.getId());
                it.setCategoryName(c.getName());
                it.setPrice(new BigDecimal(data[2]));
                it.setCondition(data[3]);
                it.setDescription(data[4]);
                User s = sellers.get(k % sellers.size());
                it.setSellerId(s.getId());
                it.setSellerName(s.getUsername());
                it.setStatus(k % 7 == 0 ? "PENDING" : "ON_SALE");
                // 演示商品配图：静态资源 static/images/items/item-01.jpg ~ item-18.jpg，与 items 数组顺序一一对应
                it.setImageUrl(String.format("/images/items/item-%02d.jpg", k + 1));
                it.setCreateTime(LocalDateTime.now().minusDays(items.length - k));
                itemRepo.save(it);
            }
        }
        // 订单
        if (orderRepo.count() == 0) {
            List<Item> items = itemRepo.findAll();
            List<User> buyers = userRepo.findAll().stream().filter(u -> "STUDENT".equals(u.getRole())).toList();
            if (!items.isEmpty() && buyers.size() >= 2) {
                for (int k = 0; k < 3 && k < items.size(); k++) {
                    Item it = items.get(k);
                    User b = buyers.get((k + 1) % buyers.size());
                    Order o = new Order();
                    o.setItemId(it.getId()); o.setItemTitle(it.getTitle());
                    o.setBuyerId(b.getId()); o.setBuyerName(b.getUsername());
                    o.setSellerId(it.getSellerId()); o.setPrice(it.getPrice());
                    o.setStatus(k == 0 ? "DONE" : "PENDING");
                    o.setCreateTime(LocalDateTime.now().minusDays(k + 2));
                    orderRepo.save(o);
                }
            }
        }
        // 演示数据补充（只执行一次）：历史订单 → 看板趋势图有数据
        if (orderRepo.count() <= 3) {
            List<Item> its = itemRepo.findAll();
            List<User> studs = userRepo.findAll().stream().filter(u -> "STUDENT".equals(u.getRole())).toList();
            String[] sts = {"DONE", "CANCELLED", "PENDING", "DONE"};
            long[] ids = {7, 12, 16, 14};
            for (int j = 0; j < ids.length; j++) {
                final long targetId = ids[j];
                Item it = its.stream().filter(x -> x.getId().equals(targetId)).findFirst().orElse(null);
                if (it == null || !"ON_SALE".equals(it.getStatus())) continue;
                User b = studs.stream().filter(s -> !s.getId().equals(it.getSellerId())).findFirst().orElse(null);
                if (b == null) continue;
                Order o = new Order();
                o.setItemId(it.getId()); o.setItemTitle(it.getTitle());
                o.setBuyerId(b.getId()); o.setBuyerName(b.getUsername());
                o.setSellerId(it.getSellerId()); o.setPrice(it.getPrice());
                o.setStatus(sts[j]);
                o.setCreateTime(LocalDateTime.now().minusDays(j + 1));
                orderRepo.save(o);
                if ("DONE".equals(sts[j])) {
                    it.setStatus("SOLD");
                    itemRepo.save(it);
                }
            }
        }
        // 收藏演示数据
        if (favoriteRepo.count() == 0) {
            List<Item> its = itemRepo.findAll();
            List<User> studs = userRepo.findAll().stream().filter(u -> "STUDENT".equals(u.getRole())).toList();
            int[][] pairs = {{0, 0}, {0, 1}, {0, 3}, {1, 3}, {2, 6}, {3, 8}, {4, 11}};
            for (int[] p : pairs) {
                if (p[0] >= studs.size() || p[1] >= its.size()) continue;
                Favorite f = new Favorite();
                f.setUserId(studs.get(p[0]).getId());
                f.setItemId(its.get(p[1]).getId());
                f.setCreateTime(LocalDateTime.now().minusHours(p[0] * 3L + p[1]));
                favoriteRepo.save(f);
            }
        }
        // 留言演示数据
        if (commentRepo.count() == 0) {
            List<Item> its = itemRepo.findAll();
            List<User> studs = userRepo.findAll().stream().filter(u -> "STUDENT".equals(u.getRole())).toList();
            Object[][] cs = {
                    {0, 1, "还在吗？可以小刀不？"},
                    {0, 2, "这本书我要了，明天下午方便面交吗？"},
                    {3, 0, "键盘手感怎么样，有发票吗？"},
                    {6, 4, "自行车可以试骑一下吗？"},
                    {8, 5, "台灯几成新？亮度够不够？"},
                    {15, 10, "显示器有没有坏点？"}
            };
            for (int i = 0; i < cs.length; i++) {
                int ii = (int) cs[i][0], si = (int) cs[i][1];
                if (ii >= its.size() || si >= studs.size()) continue;
                Item it = its.get(ii);
                User u = studs.get(si);
                ItemComment cm = new ItemComment();
                cm.setItemId(it.getId());
                cm.setUserId(u.getId());
                cm.setUsername(u.getUsername());
                cm.setNickname(u.getNickname());
                cm.setContent((String) cs[i][2]);
                cm.setCreateTime(LocalDateTime.now().minusHours((cs.length - i) * 3L));
                commentRepo.save(cm);
            }
        }
        // 通知演示数据（给 2024001 留几条未读，顶栏铃铛有红点）
        if (notificationRepo.count() == 0) {
            userRepo.findByUsername("2024001").ifPresent(u -> {
                String[][] ns = {
                        {"ORDER", "新预约提醒", "您发布的「Java 程序设计教材（第3版）」被 2024002 预约，请及时处理。"},
                        {"AUDIT", "商品审核结果", "您发布的「高等数学上下册套装」已通过审核并上架。"},
                        {"SYSTEM", "欢迎使用校园集市", "完善个人资料并发布你的第一件闲置物品吧！"}
                };
                for (int k = 0; k < ns.length; k++) {
                    Notification n = new Notification();
                    n.setUserId(u.getId());
                    n.setType(ns[k][0]);
                    n.setTitle(ns[k][1]);
                    n.setContent(ns[k][2]);
                    n.setReadFlag(k == 2);
                    n.setCreateTime(LocalDateTime.now().minusHours(k * 5L + 1));
                    notificationRepo.save(n);
                }
            });
        }
        // 操作日志演示数据（AOP 切面在真实操作时也会自动写入，这里初始化一批便于首次打开后台即可看到效果）
        if (operationLogRepo.count() == 0) {
            Object[][] logs = {
                    {"admin01", "系统", "导出商品CSV", "导出全部商品数据", 18L, true, 2L},
                    {"admin01", "商品", "审核商品", "商品[高等数学上下册套装] -> ON_SALE", 12L, true, 5L},
                    {"2024001", "商品", "发布商品", "商品[Java 程序设计教材（第3版）, 价格=18.0]", 26L, true, 9L},
                    {"2024002", "订单", "预约商品", "商品[Java 程序设计教材（第3版）] 订单#2", 15L, true, 26L},
                    {"2024001", "订单", "变更订单状态", "订单#1 -> DONE", 21L, true, 30L},
                    {"2024003", "互动", "发表留言", "商品[Java 程序设计教材（第3版）] 留言：这本书我要了，明天下午方便面交吗？", 14L, true, 48L},
                    {"2024005", "商品", "编辑商品", "商品[自行车 喜德盛 山地车, 价格=260.0]", 11L, true, 55L},
                    {"2024006", "商品", "发布商品", "商品[宿舍小台灯, 价格=25.0]", 19L, true, 73L},
                    {"admin01", "商品", "审核商品", "商品[羽毛球拍 尤尼克斯] -> REJECTED", 10L, true, 96L},
                    {"2024001", "商品", "删除商品", "商品#19", 9L, true, 120L}
            };
            for (int i = 0; i < logs.length; i++) {
                OperationLog l = new OperationLog();
                l.setUsername((String) logs[i][0]);
                l.setModule((String) logs[i][1]);
                l.setAction((String) logs[i][2]);
                l.setDetail((String) logs[i][3]);
                l.setCostMs((Long) logs[i][4]);
                l.setSuccess((Boolean) logs[i][5]);
                l.setIp("192.168.1.10");
                l.setCreateTime(LocalDateTime.now().minusMinutes((logs.length - i) * 37L));
                operationLogRepo.save(l);
            }
        }
    }
}
