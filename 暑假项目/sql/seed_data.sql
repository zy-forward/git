-- =====================================================
-- 问卷调查系统 - 大数据量测试数据（修复版）
-- 10个问卷 + 每个问卷100份答卷
-- 修复：1) 不删除问卷1和2的题目  2) 使用JSON_EXTRACT正确提取选项
-- =====================================================

-- 先清理旧数据（只清理种子数据产生的，保留问卷1和2的题目）
DELETE FROM t_answer_item;
DELETE FROM t_answer;
DELETE FROM t_question WHERE survey_id > 2;
DELETE FROM t_survey WHERE survey_id > 2;

-- =====================================================
-- 10个问卷（ID从3开始，前2个是已有的）
-- =====================================================
INSERT INTO t_survey (survey_id, creator_id, title, description, status, create_time, deadline, is_anonymous, jump_logic) VALUES
(3,  1, '在线教育平台用户体验调查', '了解用户对在线教育平台的使用体验和改进建议', 1, '2026-06-01 10:00:00', '2026-12-31 23:59:59', 1, NULL),
(4,  1, '社区居民生活满意度调查', '调查社区居民对生活环境、配套设施的满意程度', 1, '2026-05-15 09:00:00', '2026-12-31 23:59:59', 1, NULL),
(5,  1, '大学生就业意向调研', '了解应届毕业生的就业方向和期望', 1, '2026-04-20 08:00:00', '2026-12-31 23:59:59', 0, NULL),
(6,  1, '健身运动习惯调查', '调查市民的运动习惯和健身偏好', 1, '2026-03-10 10:00:00', '2026-12-31 23:59:59', 1, NULL),
(7,  1, '外卖平台服务质量评价', '评估主流外卖平台的服务质量和用户满意度', 1, '2026-06-05 11:00:00', '2026-12-31 23:59:59', 1, NULL),
(8,  1, '智能家居产品需求调研', '了解消费者对智能家居产品的认知和需求', 1, '2026-05-20 09:30:00', '2026-12-31 23:59:59', 1, NULL),
(9,  1, '新能源汽车购买意向调查', '调查消费者对新能源汽车的购买意愿和关注点', 1, '2026-04-01 08:00:00', '2026-12-31 23:59:59', 0, NULL),
(10, 1, '企业远程办公效果评估', '评估远程办公对工作效率和团队协作的影响', 1, '2026-06-15 10:00:00', '2026-12-31 23:59:59', 0, NULL),
(11, 1, '旅游出行偏好调查', '了解大众旅游出行的偏好和消费习惯', 1, '2026-05-01 09:00:00', '2026-12-31 23:59:59', 1, NULL),
(12, 1, '手机品牌忠诚度调查', '调查消费者对手机品牌的选择偏好和忠诚度', 1, '2026-06-10 10:00:00', '2026-12-31 23:59:59', 1, NULL);

-- 重置自增ID
ALTER TABLE t_survey AUTO_INCREMENT = 13;

-- =====================================================
-- 问卷3: 在线教育平台用户体验调查 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(3, 1, '您使用在线教育平台的频率是？', '["每天使用","每周3-5次","每周1-2次","每月几次","很少使用"]', 1, 1, NULL),
(3, 1, '您最常使用的在线教育平台是？', '["腾讯课堂","网易云课堂","慕课网","B站学习","Coursera","其他"]', 2, 1, NULL),
(3, 2, '您选择在线教育平台时最看重哪些因素？(可多选)', '["课程质量","价格实惠","师资力量","互动体验","证书认可度","课程数量"]', 3, 1, NULL),
(3, 3, '您对在线教育平台有什么改进建议？', NULL, 4, 0, NULL),
(3, 4, '请为在线教育平台整体体验打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 问卷4: 社区居民生活满意度调查 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(4, 1, '您对社区整体居住环境的满意度？', '["非常满意","比较满意","一般","不太满意","很不满意"]', 1, 1, NULL),
(4, 2, '您认为社区哪些方面需要改善？(可多选)', '["绿化环境","安保管理","停车设施","物业管理","噪音控制","卫生清洁"]', 2, 1, NULL),
(4, 1, '您对社区物业服务的评价？', '["非常满意","比较满意","一般","不太满意","很不满意"]', 3, 1, NULL),
(4, 3, '您希望社区增加哪些便民设施？', NULL, 4, 0, NULL),
(4, 4, '请为社区生活便利程度打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 问卷5: 大学生就业意向调研 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(5, 1, '您毕业后的首选方向是？', '["进入企业工作","考公务员/事业单位","继续深造","自主创业","自由职业"]', 1, 1, NULL),
(5, 1, '您期望的工作城市类型？', '["一线城市","新一线城市","二线城市","三线及以下城市","不限"]', 2, 1, NULL),
(5, 2, '您求职时最看重的因素？(可多选)', '["薪资待遇","发展空间","工作稳定性","工作环境","行业前景","工作生活平衡"]', 3, 1, NULL),
(5, 3, '您对当前就业形势有什么看法？', NULL, 4, 0, NULL),
(5, 4, '请对自己的就业竞争力打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 问卷6: 健身运动习惯调查 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(6, 1, '您每周运动的频率是？', '["几乎不运动","1-2次","3-4次","5次以上"]', 1, 1, NULL),
(6, 1, '您最喜欢的运动方式是？', '["跑步","游泳","健身房","球类运动","瑜伽/普拉提","骑行"]', 2, 1, NULL),
(6, 2, '您运动的主要目的是？(可多选)', '["强身健体","减肥塑形","缓解压力","社交需要","培养兴趣","竞技比赛"]', 3, 1, NULL),
(6, 3, '您在运动中遇到的最大障碍是什么？', NULL, 4, 0, NULL),
(6, 4, '请为自己的运动习惯健康程度打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 问卷7: 外卖平台服务质量评价 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(7, 1, '您最常使用的外卖平台是？', '["美团外卖","饿了么","京东到家","抖音外卖","其他"]', 1, 1, NULL),
(7, 1, '您对外卖配送速度的满意度？', '["非常满意","比较满意","一般","不太满意","很不满意"]', 2, 1, NULL),
(7, 2, '您对外卖服务最关注哪些方面？(可多选)', '["配送速度","食品质量","价格优惠","包装完好","商家服务态度","售后处理"]', 3, 1, NULL),
(7, 3, '您对外卖平台有什么建议？', NULL, 4, 0, NULL),
(7, 4, '请为外卖平台整体服务打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 问卷8: 智能家居产品需求调研 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(8, 1, '您是否使用过智能家居产品？', '["是，经常使用","是，偶尔使用","了解但未使用","完全不了解"]', 1, 1, NULL),
(8, 1, '您最感兴趣的智能家居品类是？', '["智能音箱","智能照明","智能安防","智能空调","智能厨电","全屋智能"]', 2, 1, NULL),
(8, 2, '您购买智能家居产品时最看重哪些因素？(可多选)', '["品牌口碑","价格实惠","功能实用","操作便捷","隐私安全","售后保障"]', 3, 1, NULL),
(8, 3, '您对智能家居产品有什么期待？', NULL, 4, 0, NULL),
(8, 4, '请为智能家居发展前景打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 问卷9: 新能源汽车购买意向调查 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(9, 1, '您是否有购买新能源汽车的意向？', '["已有新能源汽车","计划近期购买","考虑中","暂不考虑","坚决不买"]', 1, 1, NULL),
(9, 1, '您最关注新能源汽车的哪个方面？', '["续航里程","充电便利性","价格","安全性","品牌口碑","智能化程度"]', 2, 1, NULL),
(9, 2, '您对新能源汽车的顾虑有哪些？(可多选)', '["续航焦虑","充电桩不足","电池衰减","安全隐患","保值率低","技术不成熟"]', 3, 1, NULL),
(9, 3, '您对新能源汽车发展有什么建议？', NULL, 4, 0, NULL),
(9, 4, '请为新能源汽车整体发展前景打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 问卷10: 企业远程办公效果评估 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(10, 1, '您对远程办公的整体感受？', '["非常喜欢","比较喜欢","一般","不太喜欢","很不适应"]', 1, 1, NULL),
(10, 1, '您认为远程办公对工作效率的影响？', '["显著提升","有所提升","没有变化","有所下降","显著下降"]', 2, 1, NULL),
(10, 2, '远程办公中您遇到的主要困难？(可多选)', '["沟通不畅","自律性差","设备不足","家庭干扰","孤独感","界限模糊"]', 3, 1, NULL),
(10, 3, '您对远程办公有什么建议？', NULL, 4, 0, NULL),
(10, 4, '请为远程办公体验打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 问卷11: 旅游出行偏好调查 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(11, 1, '您每年旅游出行的次数？', '["0次","1-2次","3-5次","6次以上"]', 1, 1, NULL),
(11, 1, '您最喜欢的旅游方式是？', '["自由行","跟团游","半自助游","房车旅行","自驾游"]', 2, 1, NULL),
(11, 2, '您选择旅游目的地时最看重？(可多选)', '["自然风光","历史文化","美食体验","性价比","交通便利","安全性"]', 3, 1, NULL),
(11, 3, '您对旅游出行有什么期待或建议？', NULL, 4, 0, NULL),
(11, 4, '请为自己的旅游体验满意度打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 问卷12: 手机品牌忠诚度调查 (5题)
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules) VALUES
(12, 1, '您当前使用的手机品牌是？', '["苹果","华为","小米","OPPO","vivo","三星","其他"]', 1, 1, NULL),
(12, 1, '您更换手机的频率是？', '["半年内","1年","2年","3年","3年以上"]', 2, 1, NULL),
(12, 2, '您选择手机时最看重哪些因素？(可多选)', '["拍照效果","性能配置","续航能力","外观设计","系统体验","品牌影响力"]', 3, 1, NULL),
(12, 3, '您对当前使用的手机有什么不满意的地方？', NULL, 4, 0, NULL),
(12, 4, '请为手机品牌忠诚度打分(1-10分)', '{"maxScore":10}', 5, 1, NULL);

-- =====================================================
-- 确保问卷1和2也有题目（如果不存在则插入）
-- =====================================================
INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules)
SELECT 1, 1, '您对目前的工作环境满意度如何？', '["非常满意","比较满意","一般","不太满意","很不满意"]', 1, 1, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM t_question WHERE survey_id = 1 LIMIT 1);

INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules)
SELECT 1, 2, '您认为公司最需要改进的方面有哪些？(可多选)', '["薪资福利","工作环境","晋升机制","培训发展","团队氛围"]', 2, 1, NULL
FROM DUAL WHERE (SELECT COUNT(*) FROM t_question WHERE survey_id = 1) < 2;

INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules)
SELECT 1, 3, '请简要描述您在工作中遇到的主要困难或建议：', NULL, 3, 1, NULL
FROM DUAL WHERE (SELECT COUNT(*) FROM t_question WHERE survey_id = 1) < 3;

INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules)
SELECT 1, 4, '请为公司整体管理打分(1-10分)：', '{"maxScore":10}', 4, 1, NULL
FROM DUAL WHERE (SELECT COUNT(*) FROM t_question WHERE survey_id = 1) < 4;

INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules)
SELECT 2, 1, '您是通过什么渠道了解我们产品的？', '["朋友推荐","搜索引擎","社交媒体","广告推广","其他"]', 1, 1, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM t_question WHERE survey_id = 2 LIMIT 1);

INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules)
SELECT 2, 1, '您使用我们产品的频率是？', '["每天使用","每周几次","每月几次","偶尔使用"]', 2, 1, NULL
FROM DUAL WHERE (SELECT COUNT(*) FROM t_question WHERE survey_id = 2) < 2;

INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules)
SELECT 2, 3, '您最喜欢产品的哪个功能？为什么？', NULL, 3, 1, NULL
FROM DUAL WHERE (SELECT COUNT(*) FROM t_question WHERE survey_id = 2) < 3;

INSERT INTO t_question (survey_id, question_type, content, options, sort_order, is_required, jump_rules)
SELECT 2, 2, '您希望产品增加哪些功能？(可多选)', '["数据分析报表","移动端适配","API接口开放","协作功能","自定义主题"]', 4, 0, NULL
FROM DUAL WHERE (SELECT COUNT(*) FROM t_question WHERE survey_id = 2) < 4;

-- 更新问卷1和2的状态确保已发布
UPDATE t_survey SET create_time = '2026-07-01 10:00:00', status = 1 WHERE survey_id = 1;
UPDATE t_survey SET create_time = '2026-07-02 10:00:00', status = 1 WHERE survey_id = 2;

-- =====================================================
-- 生成100份答卷数据
-- 使用MySQL 8.0的JSON_EXTRACT正确提取选项
-- =====================================================

DELIMITER //

DROP PROCEDURE IF EXISTS generate_answers//
CREATE PROCEDURE generate_answers()
BEGIN
    DECLARE survey_idx INT DEFAULT 1;
    DECLARE answer_idx INT DEFAULT 1;
    DECLARE current_survey_id INT;
    DECLARE current_answer_id INT;
    DECLARE q_id INT;
    DECLARE q_type INT;
    DECLARE q_opts TEXT;
    DECLARE done INT DEFAULT FALSE;
    DECLARE q_cursor CURSOR FOR SELECT question_id, question_type, options FROM t_question WHERE survey_id = current_survey_id ORDER BY sort_order;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;

    -- 遍历12个问卷
    survey_loop: LOOP
        IF survey_idx > 12 THEN LEAVE survey_loop; END IF;

        SET current_survey_id = survey_idx;
        SET answer_idx = 1;

        -- 每个问卷100份答卷
        answer_loop: LOOP
            IF answer_idx > 100 THEN LEAVE answer_loop; END IF;

            -- 插入答卷主表
            INSERT INTO t_answer (survey_id, user_id, fill_ip, submit_time)
            VALUES (current_survey_id, NULL, CONCAT('192.168.', FLOOR(1 + RAND()*254), '.', FLOOR(1 + RAND()*254)),
                    DATE_ADD('2026-06-01 08:00:00', INTERVAL FLOOR(RAND()*60*24*30) SECOND));

            SET current_answer_id = LAST_INSERT_ID();

            -- 遍历该问卷所有题目
            SET done = FALSE;
            OPEN q_cursor;

            q_loop: LOOP
                FETCH q_cursor INTO q_id, q_type, q_opts;
                IF done THEN LEAVE q_loop; END IF;

                -- 根据题型生成答案
                IF q_type = 1 THEN
                    -- 单选题：使用JSON_EXTRACT正确提取选项
                    INSERT INTO t_answer_item (answer_id, question_id, answer_content)
                    VALUES (current_answer_id, q_id, generate_radio_answer(q_opts));

                ELSEIF q_type = 2 THEN
                    -- 多选题：随机选2-4个选项
                    INSERT INTO t_answer_item (answer_id, question_id, answer_content)
                    VALUES (current_answer_id, q_id, generate_checkbox_answer(q_opts));

                ELSEIF q_type = 3 THEN
                    -- 填空题：随机生成一句话
                    INSERT INTO t_answer_item (answer_id, question_id, answer_content)
                    VALUES (current_answer_id, q_id, generate_fill_answer(current_survey_id));

                ELSEIF q_type = 4 THEN
                    -- 评分题：正态分布生成1-10分
                    INSERT INTO t_answer_item (answer_id, question_id, answer_content)
                    VALUES (current_answer_id, q_id, generate_score_answer());
                END IF;

            END LOOP;

            CLOSE q_cursor;
            SET answer_idx = answer_idx + 1;
        END LOOP;

        SET survey_idx = survey_idx + 1;
    END LOOP;
END//

-- 单选题答案生成：使用JSON_EXTRACT正确提取选项
DROP FUNCTION IF EXISTS generate_radio_answer//
CREATE FUNCTION generate_radio_answer(opts TEXT) RETURNS VARCHAR(500)
NOT DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE opt_count INT;
    DECLARE selected INT;

    -- 使用JSON_LENGTH获取选项数量
    SET opt_count = JSON_LENGTH(opts);
    -- 加权随机：前面的选项概率更高
    SET selected = LEAST(FLOOR(1 + RAND() * RAND() * opt_count), opt_count);
    IF selected < 1 THEN SET selected = 1; END IF;

    -- 使用JSON_UNQUOTE + JSON_EXTRACT提取第selected个选项（0索引）
    RETURN JSON_UNQUOTE(JSON_EXTRACT(opts, CONCAT('$[', selected - 1, ']')));
END//

-- 多选题答案生成：使用JSON_EXTRACT正确提取选项
DROP FUNCTION IF EXISTS generate_checkbox_answer//
CREATE FUNCTION generate_checkbox_answer(opts TEXT) RETURNS VARCHAR(500)
NOT DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE opt_count INT;
    DECLARE selected_count INT;
    DECLARE i INT;
    DECLARE result VARCHAR(500);
    DECLARE pick INT;
    DECLARE item VARCHAR(200);
    DECLARE picked TEXT;

    SET opt_count = JSON_LENGTH(opts);
    SET selected_count = FLOOR(2 + RAND() * 3); -- 选2-4个
    IF selected_count > opt_count THEN SET selected_count = opt_count; END IF;

    SET result = '';
    SET picked = ',';
    SET i = 0;

    WHILE i < selected_count DO
        SET pick = FLOOR(1 + RAND() * opt_count);
        IF pick < 1 THEN SET pick = 1; END IF;
        IF pick > opt_count THEN SET pick = opt_count; END IF;

        -- 避免重复选择
        IF LOCATE(CONCAT(',', pick, ','), picked) = 0 THEN
            SET item = JSON_UNQUOTE(JSON_EXTRACT(opts, CONCAT('$[', pick - 1, ']')));

            IF result = '' THEN SET result = item;
            ELSE SET result = CONCAT(result, ',', item);
            END IF;
            SET picked = CONCAT(picked, pick, ',');
        END IF;
        SET i = i + 1;
    END WHILE;

    RETURN result;
END//

-- 填空题答案生成
DROP FUNCTION IF EXISTS generate_fill_answer//
CREATE FUNCTION generate_fill_answer(sid INT) RETURNS VARCHAR(500)
NOT DETERMINISTIC NO SQL
BEGIN
    DECLARE r INT;
    SET r = FLOOR(RAND() * 15);

    IF sid = 1 THEN
        CASE r
            WHEN 0 THEN RETURN '希望能增加更多的培训机会';
            WHEN 1 THEN RETURN '晋升机制不够透明，需要改进';
            WHEN 2 THEN RETURN '工作压力较大，需要更好的工作生活平衡';
            WHEN 3 THEN RETURN '团队协作氛围不错，但跨部门沟通需要改善';
            WHEN 4 THEN RETURN '建议增加弹性工作制度';
            WHEN 5 THEN RETURN '薪资与市场水平存在差距';
            WHEN 6 THEN RETURN '办公设施需要升级';
            WHEN 7 THEN RETURN '希望能有更多的团建活动';
            WHEN 8 THEN RETURN '工作内容比较单一，希望能有轮岗机会';
            WHEN 9 THEN RETURN '管理层的决策需要更加透明';
            WHEN 10 THEN RETURN '加班较多，需要优化工作流程';
            WHEN 11 THEN RETURN '新员工培训体系需要完善';
            WHEN 12 THEN RETURN '建议改善食堂伙食';
            WHEN 13 THEN RETURN '希望增加远程办公天数';
            ELSE RETURN '总体不错，继续保持';
        END CASE;
    ELSEIF sid = 2 THEN
        CASE r
            WHEN 0 THEN RETURN '数据分析功能非常实用';
            WHEN 1 THEN RETURN '界面设计可以更简洁';
            WHEN 2 THEN RETURN '希望增加批量操作功能';
            WHEN 3 THEN RETURN '移动端体验需要优化';
            WHEN 4 THEN RETURN '响应速度有待提升';
            WHEN 5 THEN RETURN '文档和帮助中心需要更详细';
            WHEN 6 THEN RETURN '协作功能很棒，继续加强';
            WHEN 7 THEN RETURN '希望能支持更多数据格式导入';
            WHEN 8 THEN RETURN '自定义功能不够灵活';
            WHEN 9 THEN RETURN '整体使用体验不错';
            WHEN 10 THEN RETURN '价格偏高，建议推出优惠方案';
            WHEN 11 THEN RETURN '客服响应很及时';
            WHEN 12 THEN RETURN '导出功能需要增强';
            WHEN 13 THEN RETURN '希望能增加模板库';
            ELSE RETURN '产品很好用，推荐给同事了';
        END CASE;
    ELSE
        CASE r
            WHEN 0 THEN RETURN '希望整体体验能持续优化';
            WHEN 1 THEN RETURN '功能比较完善，满足日常需求';
            WHEN 2 THEN RETURN '界面美观度可以提升';
            WHEN 3 THEN RETURN '响应速度需要加快';
            WHEN 4 THEN RETURN '性价比较高，推荐使用';
            WHEN 5 THEN RETURN '希望能增加更多个性化设置';
            WHEN 6 THEN RETURN '使用便捷，上手快';
            WHEN 7 THEN RETURN '偶尔出现卡顿现象';
            WHEN 8 THEN RETURN '客服服务态度好';
            WHEN 9 THEN RETURN '期待后续版本更新';
            WHEN 10 THEN RETURN '价格合理，功能实用';
            WHEN 11 THEN RETURN '新手引导需要改进';
            WHEN 12 THEN RETURN '总体满意，小问题不影响使用';
            WHEN 13 THEN RETURN '细节处理需要加强';
            ELSE RETURN '非常满意，会继续使用';
        END CASE;
    END IF;
END//

-- 评分题答案生成：正态分布倾向（集中在6-8分）
DROP FUNCTION IF EXISTS generate_score_answer//
CREATE FUNCTION generate_score_answer() RETURNS VARCHAR(10)
NOT DETERMINISTIC NO SQL
BEGIN
    DECLARE score INT;
    -- 使用多个随机数模拟正态分布，集中在6-8分
    SET score = FLOOR(3 + RAND() * 3 + RAND() * 3 + RAND() * 2);
    IF score > 10 THEN SET score = 10; END IF;
    IF score < 1 THEN SET score = 1; END IF;
    RETURN CAST(score AS CHAR);
END//

DELIMITER ;

-- 执行存储过程生成数据
CALL generate_answers();

-- 清理存储过程和函数
DROP PROCEDURE IF EXISTS generate_answers;
DROP FUNCTION IF EXISTS generate_radio_answer;
DROP FUNCTION IF EXISTS generate_checkbox_answer;
DROP FUNCTION IF EXISTS generate_fill_answer;
DROP FUNCTION IF EXISTS generate_score_answer;

-- =====================================================
-- 验证数据
-- =====================================================
SELECT '问卷数量' AS metric, COUNT(*) AS count FROM t_survey
UNION ALL
SELECT '题目数量', COUNT(*) FROM t_question
UNION ALL
SELECT '答卷数量', COUNT(*) FROM t_answer
UNION ALL
SELECT '答卷明细数量', COUNT(*) FROM t_answer_item;
