package com.survey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.survey.entity.AnswerItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AnswerItemMapper extends BaseMapper<AnswerItem> {

    List<AnswerItem> selectByAnswerId(@Param("answerId") Long answerId);

    List<AnswerItem> selectByQuestionId(@Param("questionId") Long questionId);
}
