package com.survey.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnswerExportVO {

    @ExcelProperty("答卷ID")
    private Long answerId;

    @ExcelProperty("问卷ID")
    private Long surveyId;

    @ExcelProperty("用户ID")
    private Long userId;

    @ExcelProperty("填写IP")
    private String fillIp;

    @ExcelProperty("提交时间")
    private LocalDateTime submitTime;

    @ExcelProperty("题目ID")
    private Long questionId;

    @ExcelProperty("答题内容")
    private String answerContent;
}
