package com.smartcampus.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Async;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${admin.email:${spring.mail.username}}")
    private String adminEmail;

    public boolean sendRegistrationConfirmation(String toEmail, String studentName, String eventTitle, String eventDate) {
        try {
            SimpleMailMessage studentMessage = new SimpleMailMessage();
            studentMessage.setFrom(fromEmail);
            studentMessage.setTo(toEmail);
            studentMessage.setSubject("Registration Successful: " + eventTitle);
            studentMessage.setText("Dear " + studentName + ",\n\n" +
                    "Your registration was successful.\n\n" +
                    "Event: " + eventTitle + "\n" +
                    "Date: " + eventDate + "\n\n" +
                    "Thank you,\nSmart Campus Admin");

            mailSender.send(studentMessage);
            logger.info("Registration confirmation email accepted by SMTP for event '{}'", eventTitle);
        } catch (Exception e) {
            logger.error("Could not send registration confirmation email for event '{}'", eventTitle, e);
            return false;
        }

        try {
            SimpleMailMessage adminMessage = new SimpleMailMessage();
            adminMessage.setFrom(fromEmail);
            adminMessage.setTo(adminEmail);
            adminMessage.setSubject("New Event Registration: " + eventTitle);
            adminMessage.setText("Hello Admin,\n\n" +
                    "A new student has registered for an event.\n\n" +
                    "Student Name: " + studentName + "\n" +
                    "Student Email: " + toEmail + "\n" +
                    "Event: " + eventTitle + "\n" +
                    "Date: " + eventDate + "\n\n" +
                    "Please check the admin dashboard for more details.");

            mailSender.send(adminMessage);
        } catch (Exception e) {
            logger.error("Could not send admin notification for event '{}'", eventTitle, e);
        }

        return true;
    }

    @Async
    public void sendRegistrationConfirmationAsync(String toEmail, String studentName, String eventTitle, String eventDate) {
        sendRegistrationConfirmation(toEmail, studentName, eventTitle, eventDate);
    }
}
