package com.example.travelling.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.mail.Authenticator;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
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
        sendEmailInternal(toEmail, subject, body, null, null, null, callback);
    }

    public static void sendEmailWithAttachment(
            String toEmail,
            String subject,
            String body,
            String attachmentName,
            byte[] attachmentData,
            String mimeType,
            Callback callback
    ) {
        sendEmailInternal(toEmail, subject, body, attachmentName, attachmentData, mimeType, callback);
    }

    private static void sendEmailInternal(
            String toEmail,
            String subject,
            String body,
            String attachmentName,
            byte[] attachmentData,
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

                if (attachmentData != null && attachmentData.length > 0) {
                    Multipart multipart = new MimeMultipart();

                    BodyPart textPart = new MimeBodyPart();
                    textPart.setContent(body, "text/plain; charset=UTF-8");
                    multipart.addBodyPart(textPart);

                    MimeBodyPart attachmentPart = new MimeBodyPart();
                    attachmentPart.setDataHandler(new javax.activation.DataHandler(
                            new ByteArrayDataSource(attachmentData, mimeType != null ? mimeType : "application/octet-stream")
                    ));
                    attachmentPart.setFileName(attachmentName != null ? attachmentName : "attachment");
                    multipart.addBodyPart(attachmentPart);

                    message.setContent(multipart);
                } else {
                    message.setText(body);
                }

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
