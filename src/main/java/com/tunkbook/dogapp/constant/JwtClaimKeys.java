package com.tunkbook.dogapp.constant;

public class JwtClaimKeys {
    //user
    public static final String ID="id";
    public static final String AVATAR="avatarUrl";
    public static final String EMAIL="email";
    public static final String ROLE="role";
    public static final String NAME="name";
    //doble token
    public static final String SID = "sid";//sesion id
    public static final String JTI = "jti";//token 编号
    public static final String TOKEN_TYPE = "tokenType";

    public static final String ACCESS = "access";
    public static final String REFRESH = "refresh";

    public static final String ACCESS_COOKIE = "TB_ACCESS";
    public static final String REFRESH_COOKIE = "TB_REFRESH";
    public static final String EXPIRE_TIME="expiresIn";

    public static final String Authorization="Authorization";;

    public static final String SET_COOKIE="Set-Cookie";
    public static final String LAX="Lax";
    public static final String STRICT="Strict";
}
