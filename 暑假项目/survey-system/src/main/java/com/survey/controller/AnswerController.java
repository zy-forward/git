package com.survey.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.survey.common.Constants;
import com.survey.common.Result;
import com.survey.dto.AnswerSubmitDTO;
import com.survey.entity.Answer;
import com.survey.entity.Survey;
import com.survey.service.AnswerService;
import com.survey.service.SurveyService;
import com.survey.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/answer")
public class AnswerController {

    @Autowired
    private AnswerService answerService;

    @Autowired
    private SurveyService surveyService;

    /**
     * 提交答卷（登录、游客和匿名都可）
     */
    @PostMapping("/submit")
    public Result<Void> submitAnswer(@Valid @RequestBody AnswerSubmitDTO dto, HttpServletRequest request) {
        // 从request属性获取userId（游客为负数ID，匿名用户为null）
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        // 游客身份提交：使用游客userId进行防重复校验
        if (Constants.ROLE_GUEST.equals(role)) {
            // 游客按userId防重，已在service层处理
        }
        // 获取客户端IP
        String ip = IpUtil.getIpAddress(request);
        answerService.submitAnswer(dto, userId, ip);
        return Result.success();
    }

    /**
     * 答卷分页列表
     */
    @GetMapping("/list")
    public Result<IPage<Answer>> listAnswers(
            @RequestParam Long surveyId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<Answer> result = answerService.listAnswers(surveyId, page, size);
        return Result.success(result);
    }

    /**
     * 答卷详情（仅创建者或管理员可查看）
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getAnswerDetail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        Map<String, Object> detail = answerService.getAnswerDetail(id);

        // 权限校验：管理员可查看所有，普通用户只能查看自己创建的问卷的答卷
        if (!Constants.ROLE_ADMIN.equals(role)) {
            Answer answer = (Answer) detail.get("answer");
            if (answer != null) {
                Survey survey = surveyService.getSurveyById(answer.getSurveyId());
                if (!userId.equals(survey.getCreatorId())) {
                    throw new RuntimeException("无权查看此答卷");
                }
            }
        }
        return Result.success(detail);
    }
}
