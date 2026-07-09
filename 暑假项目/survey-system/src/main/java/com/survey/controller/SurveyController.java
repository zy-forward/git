package com.survey.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.survey.common.Constants;
import com.survey.common.Result;
import com.survey.dto.SurveyCreateDTO;
import com.survey.entity.Survey;
import com.survey.service.SurveyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/survey")
public class SurveyController {

    @Autowired
    private SurveyService surveyService;

    /**
     * 创建问卷
     */
    @PostMapping
    public Result<Survey> createSurvey(@Valid @RequestBody SurveyCreateDTO dto, HttpServletRequest request) {
        Long creatorId = (Long) request.getAttribute("userId");
        Survey survey = surveyService.createSurvey(dto, creatorId);
        return Result.success(survey);
    }

    /**
     * 修改问卷
     */
    @PutMapping("/{id}")
    public Result<Survey> updateSurvey(@PathVariable Long id, @Valid @RequestBody SurveyCreateDTO dto, HttpServletRequest request) {
        checkOwnerOrAdmin(id, request);
        Survey survey = surveyService.updateSurvey(id, dto);
        return Result.success(survey);
    }

    /**
     * 删除问卷
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteSurvey(@PathVariable Long id, HttpServletRequest request) {
        checkOwnerOrAdmin(id, request);
        surveyService.deleteSurvey(id);
        return Result.success();
    }

    /**
     * 问卷详情
     */
    @GetMapping("/{id}")
    public Result<Survey> getSurveyById(@PathVariable Long id) {
        Survey survey = surveyService.getSurveyById(id);
        return Result.success(survey);
    }

    /**
     * 我的问卷列表
     */
    @GetMapping("/my")
    public Result<IPage<Survey>> listMySurveys(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long creatorId = (Long) request.getAttribute("userId");
        IPage<Survey> result = surveyService.listMySurveys(creatorId, page, size);
        return Result.success(result);
    }

    /**
     * 所有问卷列表
     */
    @GetMapping("/all")
    public Result<IPage<Survey>> listAllSurveys(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<Survey> result = surveyService.listAllSurveys(page, size);
        return Result.success(result);
    }

    /**
     * 发布问卷
     */
    @PutMapping("/{id}/publish")
    public Result<Void> publishSurvey(@PathVariable Long id, HttpServletRequest request) {
        checkOwnerOrAdmin(id, request);
        surveyService.publishSurvey(id);
        return Result.success();
    }

    /**
     * 关闭问卷
     */
    @PutMapping("/{id}/close")
    public Result<Void> closeSurvey(@PathVariable Long id, HttpServletRequest request) {
        checkOwnerOrAdmin(id, request);
        surveyService.closeSurvey(id);
        return Result.success();
    }

    /**
     * 公开接口，问卷填写页获取问卷信息（不需要登录）
     */
    @GetMapping("/public/{id}")
    public Result<Survey> getPublicSurvey(@PathVariable Long id) {
        Survey survey = surveyService.getSurveyById(id);
        return Result.success(survey);
    }

    /**
     * 校验当前用户是否为问卷创建者或管理员
     */
    private void checkOwnerOrAdmin(Long surveyId, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (Constants.ROLE_ADMIN.equals(role)) {
            return;
        }
        Long userId = (Long) request.getAttribute("userId");
        Survey survey = surveyService.getSurveyById(surveyId);
        if (!userId.equals(survey.getCreatorId())) {
            throw new RuntimeException("无权操作此问卷");
        }
    }
}
