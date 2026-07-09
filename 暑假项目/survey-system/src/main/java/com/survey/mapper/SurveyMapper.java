package com.survey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.survey.entity.Survey;
import org.apache.ibatis.annotations.Param;

public interface SurveyMapper extends BaseMapper<Survey> {

    IPage<Survey> selectByCreatorId(Page<Survey> page, @Param("creatorId") Long creatorId);

    IPage<Survey> selectAllWithCreator(Page<Survey> page);
}
