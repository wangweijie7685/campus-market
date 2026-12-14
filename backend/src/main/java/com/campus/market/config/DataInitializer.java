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
    public DataInitializer(UserRepository userRepo, CategoryRepository categoryRepo,
                           ItemRepository itemRepo, OrderRepository orderRepo) {
        this.userRepo = userRepo; this.categoryRepo = categoryRepo;
        this.itemRepo = itemRepo; this.orderRepo = orderRepo;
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
                it.setImageUrl("");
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
                    orderRepo.save(o);
                }
            }
        }
    }
}
