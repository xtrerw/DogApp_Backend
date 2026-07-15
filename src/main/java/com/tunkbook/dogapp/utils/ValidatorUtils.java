package com.tunkbook.dogapp.utils;

import cn.hutool.core.lang.Validator;

public class ValidatorUtils {
    //validar correo
    public static boolean isEmail(String email){
        return Validator.isEmail(email);
    }
}
