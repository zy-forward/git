package com.survey.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.survey.common.Constants;
import com.survey.entity.AnswerItem;
import com.survey.entity.Question;
import com.survey.entity.Survey;
import com.survey.entity.User;
import com.survey.mapper.AnswerItemMapper;
import com.survey.mapper.AnswerMapper;
import com.survey.mapper.QuestionMapper;
import com.survey.mapper.SurveyMapper;
import com.survey.mapper.UserMapper;
import com.survey.service.StatisticsService;
import com.survey.vo.QuestionStat;
import com.survey.vo.StatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private SurveyMapper surveyMapper;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private AnswerMapper answerMapper;

    @Autowired
    private AnswerItemMapper answerItemMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public StatisticsVO getSurveyStatistics(Long surveyId) {
        // 1. 查询问卷信息
        Survey survey = surveyMapper.selectById(surveyId);
        if (survey == null) {
            throw new RuntimeException("问卷不存在");
        }

        // 2. 查询答卷总数
        Integer totalAnswers = answerMapper.countBySurveyId(surveyId);

        // 3. 查询该问卷所有题目
        List<Question> questions = questionMapper.selectBySurveyId(surveyId);

        // 4. 对每道题目进行统计
        List<QuestionStat> questionStats = new ArrayList<>();
        for (Question question : questions) {
            QuestionStat stat = new QuestionStat();
            stat.setQuestionId(question.getQuestionId());
            stat.setContent(question.getContent());
            stat.setQuestionType(question.getQuestionType());

            // 查询该题目所有答题内容
            List<AnswerItem> items = answerItemMapper.selectByQuestionId(question.getQuestionId());

            if (question.getQuestionType() == Constants.QUESTION_TYPE_RADIO) {
                // 单选题：按answer_content GROUP BY计数
                Map<String, Integer> optionStats = new LinkedHashMap<>();
                for (AnswerItem item : items) {
                    String content = item.getAnswerContent();
                    if (content != null && !content.trim().isEmpty()) {
                        optionStats.put(content, optionStats.getOrDefault(content, 0) + 1);
                    }
                }
                stat.setOptionStats(optionStats);

            } else if (question.getQuestionType() == Constants.QUESTION_TYPE_CHECKBOX) {
                // 多选题：答案可能包含多个选项用逗号分隔，需要拆分统计
                Map<String, Integer> optionStats = new LinkedHashMap<>();
                for (AnswerItem item : items) {
                    String content = item.getAnswerContent();
                    if (content != null && !content.trim().isEmpty()) {
                        // 拆分多个选项（用逗号分隔）
                        String[] parts = content.split(",");
                        for (String part : parts) {
                            String trimmed = part.trim();
                            if (!trimmed.isEmpty()) {
                                optionStats.put(trimmed, optionStats.getOrDefault(trimmed, 0) + 1);
                            }
                        }
                    }
                }
                stat.setOptionStats(optionStats);

            } else if (question.getQuestionType() == Constants.QUESTION_TYPE_FILL) {
                // 填空题：返回所有answer_content列表
                List<String> fillAnswers = new ArrayList<>();
                for (AnswerItem item : items) {
                    if (item.getAnswerContent() != null && !item.getAnswerContent().trim().isEmpty()) {
                        fillAnswers.add(item.getAnswerContent());
                    }
                }
                stat.setFillAnswers(fillAnswers);

            } else if (question.getQuestionType() == Constants.QUESTION_TYPE_SCORE) {
                // 评分题：计算平均分，各分数段计数
                double sum = 0;
                int count = 0;
                // 分数段：1-2, 3-4, 5-6, 7-8, 9-10
                Map<String, Integer> scoreDistribution = new LinkedHashMap<>();
                scoreDistribution.put("1-2", 0);
                scoreDistribution.put("3-4", 0);
                scoreDistribution.put("5-6", 0);
                scoreDistribution.put("7-8", 0);
                scoreDistribution.put("9-10", 0);

                for (AnswerItem item : items) {
                    String content = item.getAnswerContent();
                    if (content != null && !content.trim().isEmpty()) {
                        try {
                            double score = Double.parseDouble(content.trim());
                            sum += score;
                            count++;

                            // 判断所属分数段
                            if (score >= 1 && score <= 2) {
                                scoreDistribution.put("1-2", scoreDistribution.get("1-2") + 1);
                            } else if (score <= 4) {
                                scoreDistribution.put("3-4", scoreDistribution.get("3-4") + 1);
                            } else if (score <= 6) {
                                scoreDistribution.put("5-6", scoreDistribution.get("5-6") + 1);
                            } else if (score <= 8) {
                                scoreDistribution.put("7-8", scoreDistribution.get("7-8") + 1);
                            } else if (score <= 10) {
                                scoreDistribution.put("9-10", scoreDistribution.get("9-10") + 1);
                            }
                        } catch (NumberFormatException ignored) {
                            // 忽略无法解析的评分
                        }
                    }
                }

                // 计算平均分
                Double avgScore = count > 0 ? Math.round(sum / count * 100) / 100.0 : null;
                stat.setAvgScore(avgScore);
                stat.setScoreDistribution(scoreDistribution);
            }

            questionStats.add(stat);
        }

        // 5. 构建并返回统计结果VO
        StatisticsVO vo = new StatisticsVO();
        vo.setSurveyId(surveyId);
        vo.setTitle(survey.getTitle());
        vo.setTotalAnswers(totalAnswers != null ? totalAnswers : 0);
        vo.setQuestionStats(questionStats);
        return vo;
    }

    @Override
    public Map<String, Object> getSystemOverview() {
        Map<String, Object> overview = new HashMap<>();

        // 总问卷数
        Long totalSurveys = surveyMapper.selectCount(null);
        overview.put("totalSurveys", totalSurveys);

        // 已发布问卷数
        QueryWrapper<Survey> pubWrapper = new QueryWrapper<>();
        pubWrapper.eq("status", Constants.SURVEY_STATUS_PUBLISHED);
        Long publishedSurveys = surveyMapper.selectCount(pubWrapper);
        overview.put("publishedSurveys", publishedSurveys);

        // 总答卷数
        Long totalAnswers = answerMapper.selectCount(null);
        overview.put("totalAnswers", totalAnswers);

        // 总用户数
        Long totalUsers = userMapper.selectCount(null);
        overview.put("totalUsers", totalUsers);

        return overview;
    }
}
