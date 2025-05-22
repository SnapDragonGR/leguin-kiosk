package org.example;

import java.util.Properties;

import jakarta.mail.*;
import jakarta.mail.internet.*;

public class Mailer {
	public static void send(String subject, String body) {
        String host = "smtp.migadu.com";
        String port = "465";
        String username = "mail@thomasvoss.com";
        String password = System.getenv("LEGUIN_EMAIL_PASSWD");

        // Email message details
        String to = "mail@thomasvoss.com";

        // SMTP properties
        Properties props = new Properties();
		props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.auth.mechanisms", "LOGIN PLAIN");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);
        props.put("mail.smtp.ssl.enable", "true");
        props.put("mail.smtp.starttls.enable", "false");

        // Create a session with an authenticator
        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(
                Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
			System.out.println("Email sent!");
        } catch (MessagingException e) {
            e.printStackTrace();
        }
	}
}