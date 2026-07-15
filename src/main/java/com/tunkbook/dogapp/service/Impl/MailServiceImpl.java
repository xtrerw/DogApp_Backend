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

    public void sendCode(String to,String code) {
        // username
        String nombreUsuario = to.split("@")[0].replaceAll("[^a-zA-Z]", "");
        //contenido de email verificado
        String asunto = "Tu código de verificación de Dogo Dogo";
        String cuerpo = String.format(
                "¡Hola %s!\n\n" +
                        "Para iniciar sesión en tu cuenta de Dogo Dogo, ingresa el siguiente código de verificación:\n\n" +
                        "%s\n\n" +
                        "Por favor, no compartas este código con nadie.\n" +
                        "El equipo de Dogo Dogo nunca te pedirá este código.",
                nombreUsuario, code
        );

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(applicationMail);
        message.setTo(to);
        message.setSubject(asunto);
        message.setText(cuerpo);

        mailSender.send(message);
        //todo 缓存到 Redis
    }
}
