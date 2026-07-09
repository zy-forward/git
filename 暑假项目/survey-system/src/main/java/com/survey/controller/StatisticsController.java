package com.survey.controller;

import com.alibaba.excel.EasyExcel;
import com.survey.common.Constants;
import com.survey.common.Result;
import com.survey.service.StatisticsService;
import com.survey.service.UserService;
import com.survey.vo.StatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private UserService userService;

    /**
     * 获取后台管理面板的全局统计数据（仅管理员）
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(role)) {
            throw new RuntimeException("无权访问");
        }
        Map<String, Object> overview = statisticsService.getSystemOverview();
        return Result.success(overview);
    }

    /**
     * 获取问卷统计结果
     */
    @GetMapping("/{surveyId}")
    public Result<StatisticsVO> getSurveyStatistics(@PathVariable Long surveyId) {
        StatisticsVO vo = statisticsService.getSurveyStatistics(surveyId);
        return Result.success(vo);
    }

    /**
     * 导出统计结果为Excel（EasyExcel实现）
     */
    @GetMapping("/{surveyId}/export")
    public void exportStatistics(@PathVariable Long surveyId, HttpServletResponse response) throws IOException {
        StatisticsVO vo = statisticsService.getSurveyStatistics(surveyId);

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("问卷统计_" + vo.getTitle(), "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        // 构建导出数据：每行包含 题目内容、题目类型、选项/分数段、计数
        List<List<String>> dataList = new ArrayList<>();
        for (StatisticsVO.QuestionStatItem stat : convertToExportData(vo)) {
            dataList.add(stat.toList());
        }

        EasyExcel.write(response.getOutputStream())
                .head(buildHead())
                .sheet("统计结果")
                .doWrite(dataList);
    }

    /**
     * 构建Excel表头
     */
    private List<List<String>> buildHead() {
        List<List<String>> head = new ArrayList<>();
        head.add(createHead("题目内容"));
        head.add(createHead("题目类型"));
        head.add(createHead("选项/分数段"));
        head.add(createHead("计数/比例"));
        return head;
    }

    private List<String> createHead(String name) {
        List<String> h = new ArrayList<>();
        h.add(name);
        return h;
    }

    /**
     * 将统计VO转换为导出数据
     */
    private List<StatisticsVO.QuestionStatItem> convertToExportData(StatisticsVO vo) {
        List<StatisticsVO.QuestionStatItem> items = new ArrayList<>();
        String[] typeNames = {"", "单选题", "多选题", "填空题", "评分题"};

        for (var qs : vo.getQuestionStats()) {
            String typeName = qs.getQuestionType() >= 1 && qs.getQuestionType() <= 4
                    ? typeNames[qs.getQuestionType()] : "未知";

            if (qs.getQuestionType() == 1 || qs.getQuestionType() == 2) {
                // 单选/多选题：输出选项统计
                if (qs.getOptionStats() != null) {
                    for (Map.Entry<String, Integer> entry : qs.getOptionStats().entrySet()) {
                        items.add(new StatisticsVO.QuestionStatItem(
                                qs.getContent(), typeName, entry.getKey(), String.valueOf(entry.getValue())
                        ));
                    }
                }
            } else if (qs.getQuestionType() == 3) {
                // 填空题：输出回答列表
                if (qs.getFillAnswers() != null) {
                    for (String answer : qs.getFillAnswers()) {
                        items.add(new StatisticsVO.QuestionStatItem(
                                qs.getContent(), typeName, "回答", answer
                        ));
                    }
                }
            } else if (qs.getQuestionType() == 4) {
                // 评分题：输出平均分和分数段分布
                items.add(new StatisticsVO.QuestionStatItem(
                        qs.getContent(), typeName, "平均分",
                        qs.getAvgScore() != null ? String.valueOf(qs.getAvgScore()) : "无数据"
                ));
                if (qs.getScoreDistribution() != null) {
                    for (Map.Entry<String, Integer> entry : qs.getScoreDistribution().entrySet()) {
                        items.add(new StatisticsVO.QuestionStatItem(
                                qs.getContent(), typeName, entry.getKey() + "分", String.valueOf(entry.getValue())
                        ));
                    }
                }
            }
        }
        return items;
    }
}
