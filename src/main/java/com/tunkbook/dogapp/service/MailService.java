package com.tunkbook.dogapp.service;

public interface MailService {
    //verify email
    void sendCode(String to);

    //verificar email
    void verifyEmail(String email, String code);
}
