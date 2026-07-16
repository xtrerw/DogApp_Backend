package com.tunkbook.dogapp.service;

import java.util.Map;

public interface MailService {
    //verify email
    void sendCode(String to);

    //verificar email
    Map<String,Object> verifyEmail(String email, String code);
}
