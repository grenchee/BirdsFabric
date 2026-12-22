package com.Grenche.BirdsFactory.Service;


import com.Grenche.BirdsFactory.DTO.Notification.NotificationEmailMessage;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServise {



    @Autowired
    private JavaMailSender javaMailSender;


    @Value("${spring.mail.username}")
    private String fromEmail;


    public void sendSimpleMail(NotificationEmailMessage notificationEmailMessage) {

        System.out.println(notificationEmailMessage.getEmail());

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(notificationEmailMessage.getEmail());
            message.setSubject(notificationEmailMessage.getHeaderMessage());
            message.setText(notificationEmailMessage.getTextMessage());
            javaMailSender.send(message);
            System.out.println("Сообщенме отправлено");
        } catch (Exception e ) {
            System.out.println("Сообщнение не отправлено");
            throw new RuntimeException("Не удалось отправить письмо: " + e.getMessage(), e);
        }

    }



}
