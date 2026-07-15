package com.tunkbook.dogapp.constant;

public class RedisConstants {
    //生成验证码用
    public static final String LOGIN_CODE_KEY="email:code:";
    //2 min
    public static final Long LOGIN_CODE_TTL=2L;
    //重置密码
    public static final String PASSWORD_RESET_KEY="email:user:";
    //5min
    public static final Long PASSWORD_RESET_TTL =10L;
    //

    //用户登录
    //redis存登录jwt
    public static final String AUTH_SESSION_KEY = "auth:session:";
    public static final String AUTH_REFRESH_KEY = "auth:refresh:";
    public static final String AUTH_BLACKLIST_AT_KEY = "auth:blacklist:at:";
    //bloomFilter 黑名单+白名单
    public static final String USER_CACHE_KEY = "user:brief:";
    public static final String BF_USER_ID = "bf:user:id";
    public static final String BF_USER_EMAIL = "bf:user:email";
}
