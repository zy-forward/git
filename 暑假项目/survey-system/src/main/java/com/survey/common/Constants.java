package com.survey.common;

public class Constants {

    private Constants() {}

    /** 返回码 */
    public static final int CODE_SUCCESS = 200;
    public static final int CODE_ERROR = 500;
    public static final int CODE_UNAUTHORIZED = 401;
    public static final int CODE_FORBIDDEN = 403;

    /** 返回消息 */
    public static final String MSG_SUCCESS = "操作成功";
    public static final String MSG_ERROR = "操作失败";
    public static final String MSG_UNAUTHORIZED = "未登录或token已过期";
    public static final String MSG_FORBIDDEN = "没有权限访问";

    /** 用户角色 */
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";
    public static final String ROLE_GUEST = "GUEST";

    /** 游客token有效期：24小时（毫秒） */
    public static final long GUEST_TOKEN_EXPIRATION = 24 * 60 * 60 * 1000L;

    /** 问卷状态 */
    public static final int SURVEY_STATUS_DRAFT = 0;
    public static final int SURVEY_STATUS_PUBLISHED = 1;
    public static final int SURVEY_STATUS_CLOSED = 2;

    /** 题目类型 */
    public static final int QUESTION_TYPE_RADIO = 1;
    public static final int QUESTION_TYPE_CHECKBOX = 2;
    public static final int QUESTION_TYPE_FILL = 3;
    public static final int QUESTION_TYPE_SCORE = 4;

    /** JWT请求头 */
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
}
