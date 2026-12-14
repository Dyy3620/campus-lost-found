-- =====================================================================
--  校园失物招领平台 —— 测试数据脚本
--  依赖：先执行 schema.sql
--  执行方式：mysql -u root -p campus_lost_found < test-data.sql
--
--  所有账号的登录密码均为：123456（管理员账号 tl，姓名 陶磊）（数据库中是 BCrypt 散列值）
-- =====================================================================

USE campus_lost_found;

-- ---------------------------------------------------------------------
-- 用户（密码 123456 的 BCrypt 散列）
-- ---------------------------------------------------------------------
INSERT INTO t_user (id, username, password, real_name, phone, role, created_at)
VALUES (1, 'tl', '$2a$10$AMPM6ZSCQnq.5NXFTwZXZuGiw6Bz7BKmrOeyY8wfh7.NToQLPYvjG', '陶磊', '13800000001', 'ADMIN', NOW() - INTERVAL 40 DAY),
       (2, 'zhangsan', '$2a$10$AMPM6ZSCQnq.5NXFTwZXZuGiw6Bz7BKmrOeyY8wfh7.NToQLPYvjG', '张三', '13800000002', 'USER', NOW() - INTERVAL 35 DAY),
       (3, 'lisi', '$2a$10$AMPM6ZSCQnq.5NXFTwZXZuGiw6Bz7BKmrOeyY8wfh7.NToQLPYvjG', '李四', '13800000003', 'USER', NOW() - INTERVAL 30 DAY);

-- ---------------------------------------------------------------------
-- 物品分类
-- ---------------------------------------------------------------------
INSERT INTO t_category (id, name, icon, sort_order)
VALUES (1, '证件卡片', '🪪', 1),
       (2, '电子设备', '📱', 2),
       (3, '书籍资料', '📚', 3),
       (4, '钥匙', '🔑', 4),
       (5, '生活用品', '🧴', 5),
       (6, '运动器材', '🏀', 6);

-- ---------------------------------------------------------------------
-- 失物招领信息
-- ---------------------------------------------------------------------
INSERT INTO t_item (id, title, item_type, category_id, happen_time, location, description,
                    contact_name, contact_phone, status, publisher_id, created_at, updated_at)
VALUES
-- 待认领
(1, '图书馆三楼丢失一张校园卡', 'LOST', 1, NOW() - INTERVAL 2 DAY, '图书馆三楼自习区 A 区',
 '卡面姓名：张三，学号 2023xxxx21。捡到的同学请帮忙联系，非常感谢！', '张三', '13800000002',
 'PUBLISHED', 2, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY),

(3, '教学楼 A301 遗失一把黑色长柄雨伞', 'LOST', 5, NOW() - INTERVAL 3 DAY, '教学楼 A 座 301 教室',
 '黑色长柄伞，伞柄有一个银色金属环，伞面内侧贴着一张姓名贴。', '张三', '13800000002',
 'PUBLISHED', 2, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY),

(4, '在体育馆篮球场拾到 AirPods 耳机一只', 'FOUND', 2, NOW() - INTERVAL 1 DAY, '体育馆一楼篮球场西侧看台',
 '白色 AirPods 耳机单只（左耳），耳机盒缺失。请说出耳机上的刻字内容来认领。', '陶磊', '13800000001',
 'PUBLISHED', 1, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY),

(5, '丢失《高等数学》教材（第七版 上册）', 'LOST', 3, NOW() - INTERVAL 6 DAY, '一号教学楼 205 教室',
 '书内夹着一张草稿纸，扉页写了名字。期末复习急需，麻烦捡到的同学联系我。', '李四', '13800000003',
 'PUBLISHED', 3, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY),

(7, '实验楼 402 丢失一副黑色框架眼镜', 'LOST', 5, NOW() - INTERVAL 4 DAY, '实验楼 402 机房',
 '黑色细框眼镜，度数较高，没有镜盒。离开机房时落在 12 号机位。', '李四', '13800000003',
 'PUBLISHED', 3, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY),

(8, '在操场看台捡到一个蓝色保温杯', 'FOUND', 5, NOW() - INTERVAL 12 HOUR, '东区操场看台第三排',
 '蓝色 500ml 保温杯，杯身贴有卡通贴纸，杯内有柠檬片。', '陶磊', '13800000001',
 'PUBLISHED', 1, NOW() - INTERVAL 12 HOUR, NOW() - INTERVAL 12 HOUR),

(9, '图书馆二楼丢失白色移动电源', 'LOST', 2, NOW() - INTERVAL 8 HOUR, '图书馆二楼靠窗座位',
 '白色 20000mAh 移动电源，数据线是 Type-C 接口，充电口附近有磨损痕迹。', '张三', '13800000002',
 'PUBLISHED', 2, NOW() - INTERVAL 8 HOUR, NOW() - INTERVAL 8 HOUR),

(10, '东区篮球场捡到一个篮球', 'FOUND', 6, NOW() - INTERVAL 2 DAY, '东区篮球场 3 号场地',
 '橙色 7 号篮球，球面用黑色记号笔写了「信管 2301」字样。', '李四', '13800000003',
 'PUBLISHED', 3, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY),

(12, '教学楼 B 座走廊捡到一支钢笔', 'FOUND', 3, NOW() - INTERVAL 5 DAY, '教学楼 B 座二层走廊',
 '黑色金属钢笔，笔帽刻有英文缩写，笔夹略有松动。', '张三', '13800000002',
 'PUBLISHED', 2, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY),

-- 已认领
(2, '在第二食堂捡到一串宿舍钥匙', 'FOUND', 4, NOW() - INTERVAL 7 DAY, '第二食堂一层 3 号窗口附近',
 '钥匙串上有 4 把钥匙和一个蓝色门禁扣，钥匙扣是卡通熊猫造型。', '李四', '13800000003',
 'CLAIMED', 3, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 6 DAY),

(6, '3 号宿舍楼下捡到一张学生证', 'FOUND', 1, NOW() - INTERVAL 9 DAY, '3 号宿舍楼下快递柜旁',
 '学生证内页信息清晰，失主为信息学院 2023 级学生。', '张三', '13800000002',
 'CLAIMED', 2, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 8 DAY),

(13, '5 号宿舍楼门口丢失宿舍钥匙', 'LOST', 4, NOW() - INTERVAL 10 DAY, '5 号宿舍楼一层门口',
 '红色钥匙绳，上面挂着一个小挂件，钥匙共两把。', '李四', '13800000003',
 'CLAIMED', 3, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 9 DAY),

-- 已关闭
(11, '校门口超市丢失一张校园联名公交卡', 'LOST', 1, NOW() - INTERVAL 15 DAY, '校门口便利店',
 '公交卡卡号后四位 8821，卡套是透明塑料壳。', '陶磊', '13800000001',
 'CLOSED', 1, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 13 DAY),

(14, '第一食堂捡到一把红色折叠雨伞', 'FOUND', 5, NOW() - INTERVAL 20 DAY, '第一食堂二层',
 '红色折叠伞，伞骨有一处轻微变形。', '陶磊', '13800000001',
 'CLOSED', 1, NOW() - INTERVAL 20 DAY, NOW() - INTERVAL 18 DAY);

-- ---------------------------------------------------------------------
-- 认领申请（拓展功能）：与上面信息状态保持一致
-- ---------------------------------------------------------------------
INSERT INTO t_claim (id, item_id, applicant_id, message, status, created_at, handled_at)
VALUES (1, 2, 2, '钥匙串上有熊猫挂件，蓝色门禁扣是我宿舍的，可以核对门禁卡号。', 'APPROVED',
        NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY),
       (2, 4, 3, '耳机上刻了「LS2023」，应该是我的，可以现场解锁手机验证。', 'PENDING',
        NOW() - INTERVAL 20 HOUR, NULL),
       (3, 4, 2, '我也丢了一只 AirPods，不过不确定是不是这一只，能否拍照确认？', 'PENDING',
        NOW() - INTERVAL 16 HOUR, NULL),
       (4, 6, 3, '学生证是我同学的，他上周在宿舍楼下丢的，麻烦联系 13800000003。', 'APPROVED',
        NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 8 DAY),
       (5, 13, 2, '我捡到过这串红色钥匙绳的钥匙，已经交给 5 号宿舍楼管理员。', 'APPROVED',
        NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 9 DAY),
       (6, 14, 3, '红色折叠伞好像是我丢的。', 'REJECTED',
        NOW() - INTERVAL 19 DAY, NOW() - INTERVAL 18 DAY);

-- ---------------------------------------------------------------------
-- 自增主键从当前最大值继续递增，避免后续插入主键冲突
-- ---------------------------------------------------------------------
ALTER TABLE t_user AUTO_INCREMENT = 10;
ALTER TABLE t_category AUTO_INCREMENT = 20;
ALTER TABLE t_item AUTO_INCREMENT = 30;
ALTER TABLE t_claim AUTO_INCREMENT = 30;
