package com.tunkbook.dogapp.service;

public interface MailService {
    //verify email
    void sendCode(String to,String code);

}
