package com.survey.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.survey.entity.Answer;
import com.survey.entity.AnswerItem;
import com.survey.mapper.AnswerItemMapper;
import com.survey.mapper.AnswerMapper;
import com.survey.vo.AnswerExportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    @Autowired
    private AnswerMapper answerMapper;

    @Autowired
    private AnswerItemMapper answerItemMapper;

    /**
     * 导出答卷明细Excel
     */
    @GetMapping("/{surveyId}/answers")
    public void exportAnswers(@PathVariable Long surveyId, HttpServletResponse response) throws IOException {
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("答卷明细_survey_" + surveyId, "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        // 查询该问卷所有答卷
        QueryWrapper<Answer> answerQuery = new QueryWrapper<>();
        answerQuery.eq("survey_id", surveyId);
        List<Answer> answers = answerMapper.selectList(answerQuery);

        // 构建导出数据：每条answer_item一行
        List<AnswerExportVO> exportList = new ArrayList<>();
        for (Answer answer : answers) {
            List<AnswerItem> items = answerItemMapper.selectByAnswerId(answer.getAnswerId());
            for (AnswerItem item : items) {
                AnswerExportVO vo = new AnswerExportVO();
                vo.setAnswerId(answer.getAnswerId());
                vo.setSurveyId(answer.getSurveyId());
                vo.setUserId(answer.getUserId());
                vo.setFillIp(answer.getFillIp());
                vo.setSubmitTime(answer.getSubmitTime());
                vo.setQuestionId(item.getQuestionId());
                vo.setAnswerContent(item.getAnswerContent());
                exportList.add(vo);
            }
        }

        // 使用EasyExcel写入
        EasyExcel.write(response.getOutputStream(), AnswerExportVO.class)
                .sheet("答卷明细")
                .doWrite(exportList);
    }
}
