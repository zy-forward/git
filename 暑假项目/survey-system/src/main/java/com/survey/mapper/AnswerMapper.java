package com.survey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.survey.entity.Answer;
import org.apache.ibatis.annotations.Param;

public interface AnswerMapper extends BaseMapper<Answer> {

    IPage<Answer> selectBySurveyId(Page<Answer> page, @Param("surveyId") Long surveyId);

    Integer countBySurveyId(@Param("surveyId") Long surveyId);

    Answer selectByUserIdAndSurveyId(@Param("userId") Long userId, @Param("surveyId") Long surveyId);

    Answer selectByIpAndSurveyId(@Param("fillIp") String fillIp, @Param("surveyId") Long surveyId);
}
