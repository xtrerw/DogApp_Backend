package com.tunkbook.dogapp.service.Impl;

import com.tunkbook.dogapp.service.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailServiceImpl implements MailService {
    @Value("${spring.mail.username}")
    private String applicationMail;
    @Autowired
    private JavaMailSender mailSender;

    public void sendVerifyEmail(String to) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(applicationMail);
        message.setTo(to);
        message.setSubject("Verifica Tu Correo");
        message.setText("Clic el enlace para verificar tu email: ");

        mailSender.send(message);
    }
}
