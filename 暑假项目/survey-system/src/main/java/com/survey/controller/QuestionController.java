package com.survey.controller;

import com.survey.common.Result;
import com.survey.dto.QuestionBatchDTO;
import com.survey.entity.Question;
import com.survey.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/question")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    /**
     * 批量保存题目
     */
    @PostMapping("/batch")
    public Result<Void> batchSaveQuestions(@Valid @RequestBody QuestionBatchDTO dto) {
        questionService.batchSaveQuestions(dto);
        return Result.success();
    }

    /**
     * 获取问卷题目列表
     */
    @GetMapping("/survey/{surveyId}")
    public Result<List<Question>> getQuestionsBySurveyId(@PathVariable Long surveyId) {
        List<Question> questions = questionService.getQuestionsBySurveyId(surveyId);
        return Result.success(questions);
    }

    /**
     * 删除题目
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success();
    }
}
