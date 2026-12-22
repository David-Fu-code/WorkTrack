package com.david.worktrack.common.email;


import com.david.worktrack.common.exception.EmailSendingException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmtpEmailSender implements EmailSender{

    private final JavaMailSender mailSender;

    @Override
    public void send(String to, String subject, String content) {

        try {
           MimeMessage mimeMessage = mailSender.createMimeMessage();
           MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

           helper.setTo(to);
           helper.setSubject(subject);
           helper.setText(content, true);
           helper.setFrom("example@example.com");

           mailSender.send(mimeMessage);

       }catch (MessagingException | MailException e) {
            log.error("Failed to send email to {}", to, e);
           throw new EmailSendingException("Unable to send email at this time", e);
       }

    }
}
