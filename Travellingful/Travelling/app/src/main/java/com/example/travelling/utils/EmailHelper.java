package com.example.travelling.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.activation.DataHandler;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

/**
 * Lightweight SMTP helper for sending transactional emails (OTP, booking confirmations).
 */
public class EmailHelper {

    public interface Callback {
        void onSuccess();
        void onError(String message);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private EmailHelper() {}

    public static void sendEmail(String toEmail, String subject, String body, Callback callback) {
        EXECUTOR.execute(() -> {
            if (!EmailConfig.isConfigured()) {
                postError("Email config is missing. Update EmailConfig with real SMTP credentials.", callback);
                return;
            }

            try {
                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", EmailConfig.SMTP_HOST);
                props.put("mail.smtp.port", EmailConfig.SMTP_PORT);

                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(EmailConfig.SENDER_EMAIL, EmailConfig.SENDER_PASSWORD);
                    }
                });

                Message message = new MimeMessage(session);
                InternetAddress fromAddress = new InternetAddress(EmailConfig.SENDER_EMAIL, EmailConfig.SENDER_NAME);
                message.setFrom(fromAddress);
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                message.setSubject(subject);
                message.setText(body);

                Transport.send(message);
                postSuccess(callback);
            } catch (Exception e) {
                postError(e.getMessage(), callback);
            }
        });
    }

    public static void sendEmailWithAttachment(
            String toEmail,
            String subject,
            String body,
            String attachmentFileName,
            byte[] attachmentBytes,
            String mimeType,
            Callback callback
    ) {
        EXECUTOR.execute(() -> {
            if (!EmailConfig.isConfigured()) {
                postError("Email config is missing. Update EmailConfig with real SMTP credentials.", callback);
                return;
            }

            try {
                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", EmailConfig.SMTP_HOST);
                props.put("mail.smtp.port", EmailConfig.SMTP_PORT);

                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(EmailConfig.SENDER_EMAIL, EmailConfig.SENDER_PASSWORD);
                    }
                });

                Message message = new MimeMessage(session);
                InternetAddress fromAddress = new InternetAddress(EmailConfig.SENDER_EMAIL, EmailConfig.SENDER_NAME);
                message.setFrom(fromAddress);
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                message.setSubject(subject);

                MimeBodyPart textPart = new MimeBodyPart();
                textPart.setText(body);

                MimeBodyPart attachmentPart = new MimeBodyPart();
                ByteArrayDataSource dataSource = new ByteArrayDataSource(attachmentBytes, mimeType);
                attachmentPart.setDataHandler(new DataHandler(dataSource));
                attachmentPart.setFileName(attachmentFileName);

                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(textPart);
                multipart.addBodyPart(attachmentPart);

                message.setContent(multipart);

                Transport.send(message);
                postSuccess(callback);
            } catch (Exception e) {
                postError(e.getMessage(), callback);
            }
        });
    }

    private static void postSuccess(Callback callback) {
        if (callback != null) {
            MAIN_HANDLER.post(callback::onSuccess);
        }
    }

    private static void postError(String message, Callback callback) {
        if (callback != null) {
            MAIN_HANDLER.post(() -> callback.onError(message));
        }
    }
}
