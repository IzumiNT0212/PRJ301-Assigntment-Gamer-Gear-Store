package utils;

import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public final class MailUtil {

    private MailUtil() {
    }

    public static boolean send(
            String recipient,
            String subject,
            String html) {

        final String username = AppConfig.get(
                "mail.username"
        );

        final String appPassword = AppConfig.get(
                "mail.appPassword"
        );

        String host = AppConfig.get("mail.host");
        String port = AppConfig.get("mail.port");
        String fromName = AppConfig.get(
                "mail.fromName"
        );

        if (isBlank(username)
                || isBlank(appPassword)
                || isBlank(host)
                || isBlank(port)) {

            System.err.println(
                    "[MAIL] Missing Gmail configuration. "
                    + "Check app.properties in WEB-INF/classes."
            );

            return false;
        }

        try {
            Properties properties = new Properties();

            properties.put(
                    "mail.smtp.auth",
                    "true"
            );

            properties.put(
                    "mail.smtp.starttls.enable",
                    "true"
            );

            properties.put(
                    "mail.smtp.starttls.required",
                    "true"
            );

            properties.put(
                    "mail.smtp.host",
                    host
            );

            properties.put(
                    "mail.smtp.port",
                    port
            );

            properties.put(
                    "mail.smtp.connectiontimeout",
                    "10000"
            );

            properties.put(
                    "mail.smtp.timeout",
                    "10000"
            );

            properties.put(
                    "mail.smtp.writetimeout",
                    "10000"
            );

            Session session = Session.getInstance(
                    properties,
                    new Authenticator() {
                        @Override
                        protected PasswordAuthentication
                                getPasswordAuthentication() {

                            return new PasswordAuthentication(
                                    username,
                                    appPassword
                            );
                        }
                    }
            );

            MimeMessage message = new MimeMessage(
                    session
            );

            message.setFrom(
                    new InternetAddress(
                            username,
                            isBlank(fromName)
                                    ? "GamerGear Store"
                                    : fromName,
                            "UTF-8"
                    )
            );

            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(
                            recipient,
                            false
                    )
            );

            message.setSubject(
                    subject,
                    "UTF-8"
            );

            message.setContent(
                    html,
                    "text/html; charset=UTF-8"
            );

            Transport.send(message);

            System.out.println(
                    "[MAIL] Email sent to: "
                    + recipient
            );

            return true;

        } catch (Exception exception) {
            System.err.println(
                    "[MAIL] Cannot send email to "
                    + recipient
                    + ": "
                    + exception.getMessage()
            );

            return false;
        }
    }

    private static boolean isBlank(String value) {
        return value == null
                || value.trim().isEmpty();
    }
}
