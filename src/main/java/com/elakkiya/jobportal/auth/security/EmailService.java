package com.elakkiya.jobportal.auth.security;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    public void sendVerificationEmail(String to,String token){
        //this is a simple text email , later can switch to HTML templates
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject("AIJobMatcher - Email verification");
        msg.setText("Your verification code is: " + token + "\nThis code expires in 10 minutes.");
        mailSender.send(msg);
    }
}
