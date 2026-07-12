package com.Projects.NotificationService.EmailProvider;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.Projects.NotificationService.entites.EmailSendResult;

//@Service
//@RequiredArgsConstructor
//public class GmailEmailProvider implements EmailProvider{
//	private final JavaMailSender mailSender;
//	
//    @Override
//    public void send(String recipient,String subject,String body) {
//
//        try {            
//            SimpleMailMessage message = new SimpleMailMessage();
//            message.setTo(recipient);
//            message.setSubject(subject);
//            message.setText(body);
//            mailSender.send(message);
//
//        } 
//        catch (Exception ex) {
//
//            throw new RuntimeException("Failed to send email",ex);
//        }
//    }
//}
@Service
@RequiredArgsConstructor
public class GmailEmailProvider implements EmailProvider {

    private final JavaMailSender mailSender;

    @Override
    public EmailSendResult send(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);

            return EmailSendResult.builder()
                    .success(true)
                    .providerMessage("Email sent successfully via Gmail SMTP")
                    .providerMessageId(null) // SMTP doesn't give strong ID
                    .build();

        } catch (Exception ex) {
            return EmailSendResult.builder()
                    .success(false)
                    .providerMessage(ex.getMessage())
                    .errorCode(ex.getClass().getSimpleName())
                    .build();
        }
    }
}