package com.campus.lostfound.config;

import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimStatus;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 兜底演示模式（profile=demo）的初始化数据。
 *
 * <p>当运行环境无法启动 MySQL 时，应用会切换到 H2 内存数据库；
 * 这里用代码插入与 sql/test-data.sql 等价的演示数据，
 * 保证页面上的统计、列表、认领记录都能正常展示。</p>
 */
@Component
@Profile("demo")
public class DemoDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(UserRepository userRepository,
                              CategoryRepository categoryRepository,
                              ItemRepository itemRepository,
                              ClaimRepository claimRepository,
                              PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        User admin = user("tl", "陶磊", "13800000001", "ADMIN");
        User zhangsan = user("zhangsan", "张三", "13800000002", "USER");
        User lisi = user("lisi", "李四", "13800000003", "USER");

        Category card = category("证件卡片", "🪪", 1);
        Category device = category("电子设备", "📱", 2);
        Category book = category("书籍资料", "📚", 3);
        Category key = category("钥匙", "🔑", 4);
        Category life = category("生活用品", "🧴", 5);
        Category sport = category("运动器材", "🏀", 6);

        Item i1 = item("图书馆三楼丢失一张校园卡", ItemType.LOST, card, 2, "图书馆三楼自习区 A 区",
                "卡面姓名：张三，学号 2023xxxx21。捡到的同学请帮忙联系，非常感谢！", zhangsan, ItemStatus.PUBLISHED);
        Item i2 = item("在第二食堂捡到一串宿舍钥匙", ItemType.FOUND, key, 7, "第二食堂一层 3 号窗口附近",
                "钥匙串上有 4 把钥匙和一个蓝色门禁扣，钥匙扣是卡通熊猫造型。", lisi, ItemStatus.CLAIMED);
        Item i3 = item("教学楼 A301 遗失一把黑色长柄雨伞", ItemType.LOST, life, 3, "教学楼 A 座 301 教室",
                "黑色长柄伞，伞柄有一个银色金属环，伞面内侧贴着一张姓名贴。", zhangsan, ItemStatus.PUBLISHED);
        Item i4 = item("在体育馆篮球场拾到 AirPods 耳机一只", ItemType.FOUND, device, 1, "体育馆一楼篮球场西侧看台",
                "白色 AirPods 耳机单只（左耳），耳机盒缺失。请说出耳机上的刻字内容来认领。", admin, ItemStatus.PUBLISHED);
        Item i5 = item("丢失《高等数学》教材（第七版 上册）", ItemType.LOST, book, 6, "一号教学楼 205 教室",
                "书内夹着一张草稿纸，扉页写了名字。期末复习急需。", lisi, ItemStatus.PUBLISHED);
        Item i6 = item("3 号宿舍楼下捡到一张学生证", ItemType.FOUND, card, 9, "3 号宿舍楼下快递柜旁",
                "学生证内页信息清晰，失主为信息学院 2023 级学生。", zhangsan, ItemStatus.CLAIMED);
        Item i7 = item("实验楼 402 丢失一副黑色框架眼镜", ItemType.LOST, life, 4, "实验楼 402 机房",
                "黑色细框眼镜，度数较高，没有镜盒。离开机房时落在 12 号机位。", lisi, ItemStatus.PUBLISHED);
        Item i8 = item("在操场看台捡到一个蓝色保温杯", ItemType.FOUND, life, 0, "东区操场看台第三排",
                "蓝色 500ml 保温杯，杯身贴有卡通贴纸，杯内有柠檬片。", admin, ItemStatus.PUBLISHED);
        Item i9 = item("图书馆二楼丢失白色移动电源", ItemType.LOST, device, 0, "图书馆二楼靠窗座位",
                "白色 20000mAh 移动电源，数据线是 Type-C 接口，充电口附近有磨损痕迹。", zhangsan, ItemStatus.PUBLISHED);
        Item i10 = item("东区篮球场捡到一个篮球", ItemType.FOUND, sport, 2, "东区篮球场 3 号场地",
                "橙色 7 号篮球，球面用黑色记号笔写了「信管 2301」字样。", lisi, ItemStatus.PUBLISHED);
        Item i11 = item("校门口超市丢失一张校园联名公交卡", ItemType.LOST, card, 15, "校门口便利店",
                "公交卡卡号后四位 8821，卡套是透明塑料壳。", admin, ItemStatus.CLOSED);
        Item i12 = item("教学楼 B 座走廊捡到一支钢笔", ItemType.FOUND, book, 5, "教学楼 B 座二层走廊",
                "黑色金属钢笔，笔帽刻有英文缩写，笔夹略有松动。", zhangsan, ItemStatus.PUBLISHED);
        Item i13 = item("5 号宿舍楼门口丢失宿舍钥匙", ItemType.LOST, key, 10, "5 号宿舍楼一层门口",
                "红色钥匙绳，上面挂着一个小挂件，钥匙共两把。", lisi, ItemStatus.CLAIMED);
        Item i14 = item("第一食堂捡到一把红色折叠雨伞", ItemType.FOUND, life, 20, "第一食堂二层",
                "红色折叠伞，伞骨有一处轻微变形。", admin, ItemStatus.CLOSED);

        claim(i2, zhangsan, "钥匙串上有熊猫挂件，蓝色门禁扣是我宿舍的，可以核对门禁卡号。", ClaimStatus.APPROVED, 6);
        claim(i4, lisi, "耳机上刻了「LS2023」，应该是我的，可以现场解锁手机验证。", ClaimStatus.PENDING, 1);
        claim(i4, zhangsan, "我也丢了一只 AirPods，不过不确定是不是这一只，能否拍照确认？", ClaimStatus.PENDING, 1);
        claim(i6, lisi, "学生证是我同学的，他上周在宿舍楼下丢的。", ClaimStatus.APPROVED, 8);
        claim(i13, zhangsan, "我捡到过这串红色钥匙绳的钥匙，已经交给 5 号宿舍楼管理员。", ClaimStatus.APPROVED, 9);
        claim(i14, lisi, "红色折叠伞好像是我丢的。", ClaimStatus.REJECTED, 18);
    }

    private User user(String username, String realName, String phone, String role) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode("123456"));
        u.setRealName(realName);
        u.setPhone(phone);
        u.setRole(role);
        return userRepository.save(u);
    }

    private Category category(String name, String icon, int sort) {
        Category c = new Category();
        c.setName(name);
        c.setIcon(icon);
        c.setSortOrder(sort);
        return categoryRepository.save(c);
    }

    private Item item(String title, ItemType type, Category category, int daysAgo, String location,
                      String description, User publisher, ItemStatus status) {
        Item i = new Item();
        i.setTitle(title);
        i.setItemType(type);
        i.setCategory(category);
        i.setHappenTime(LocalDateTime.now().minusDays(daysAgo));
        i.setLocation(location);
        i.setDescription(description);
        i.setContactName(publisher.getRealName());
        i.setContactPhone(publisher.getPhone());
        i.setPublisher(publisher);
        i.setStatus(status);
        Item saved = itemRepository.save(i);
        saved.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
        return itemRepository.save(saved);
    }

    private void claim(Item item, User applicant, String message, ClaimStatus status, int daysAgo) {
        Claim c = new Claim();
        c.setItem(item);
        c.setApplicant(applicant);
        c.setMessage(message);
        c.setStatus(status);
        c.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
        if (status != ClaimStatus.PENDING) {
            c.setHandledAt(LocalDateTime.now().minusDays(Math.max(daysAgo - 1, 0)));
        }
        claimRepository.save(c);
    }
}
