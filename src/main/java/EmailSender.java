import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.io.BufferedReader;
import java.util.Properties;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class EmailSender {
    private static final String DEFAULT_HOST = "smtp.gmail.com";
    private static final String DEFAULT_PORT = "587";
    private static final Properties FILE_CONFIG = loadDotEnv();

    private static Properties loadDotEnv() {
        Properties properties = new Properties();
        File envFile = new File(".env");

        if (!envFile.exists()) {
            return properties;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(envFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }

                int separatorIndex = trimmedLine.indexOf('=');
                if (separatorIndex <= 0) {
                    continue;
                }

                String key = trimmedLine.substring(0, separatorIndex).trim();
                String value = trimmedLine.substring(separatorIndex + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                properties.setProperty(key, value);
            }
        } catch (IOException e) {
            System.err.println("Failed to read .env file: " + e.getMessage());
        }

        return properties;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private static String getConfig(String propertyName, String envName, String alternateEnvName, String defaultValue) {
        String value = System.getProperty(propertyName);
        value = firstNonBlank(
                value,
                System.getenv(envName),
                System.getenv(alternateEnvName),
                FILE_CONFIG.getProperty(envName),
                FILE_CONFIG.getProperty(alternateEnvName)
        );
        if (value == null) {
            return defaultValue;
        }
        return value;
    }

    private static boolean isEmailConfigured() {
        return !getSenderEmail().isBlank() && !getPassword().isBlank();
    }

    private static String getHost() {
        return getConfig("crs.smtp.host", "CRS_SMTP_HOST", "SMTP_HOST", DEFAULT_HOST);
    }

    private static String getPort() {
        return getConfig("crs.smtp.port", "CRS_SMTP_PORT", "SMTP_PORT", DEFAULT_PORT);
    }

    private static String getSenderEmail() {
        return getConfig("crs.smtp.email", "CRS_SMTP_EMAIL", "SMTP_EMAIL", "");
    }

    private static String getPassword() {
        return getConfig("crs.smtp.password", "CRS_SMTP_PASSWORD", "SMTP_PASSWORD", "");
    }

    private static Session createSession() {
        String senderEmail = getSenderEmail();
        String password = getPassword();

        Properties properties = new Properties();
        properties.put("mail.smtp.host", getHost());
        properties.put("mail.smtp.port", getPort());
        properties.put("mail.smtp.auth", true);
        properties.put("mail.smtp.starttls.enable", true);

        return Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, password);
            }
        });
    }

    private static void logMissingConfiguration() {
        System.err.println("Email is not configured. Set CRS_SMTP_EMAIL/CRS_SMTP_PASSWORD or SMTP_EMAIL/SMTP_PASSWORD in .env, environment variables, or JVM properties.");
    }

    public static void sendEmail(String recipientEmail, String subject, String bodyText) {
        if (!isEmailConfigured()) {
            logMissingConfiguration();
            return;
        }

        Session session = createSession();
        String senderEmail = getSenderEmail();

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);

            MimeBodyPart mimeBodyPart = new MimeBodyPart();
            mimeBodyPart.setText(bodyText);

            MimeMultipart mimeMultipart = new MimeMultipart();
            mimeMultipart.addBodyPart(mimeBodyPart);

            // Message contain headers and content
            // This will set the content of the message
            message.setContent(mimeMultipart);

            Transport.send(message);
            System.out.println("Email sent successfully to " + recipientEmail);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void sendEmail(String recipientEmail, String subject, String bodyText, String attachmentPath) {
        if (!isEmailConfigured()) {
            logMissingConfiguration();
            return;
        }

        Session session = createSession();
        String senderEmail = getSenderEmail();

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);

            // Body part
            MimeBodyPart mimeBodyPart = new MimeBodyPart();
            mimeBodyPart.setText(bodyText);

            // Attachment part
            MimeBodyPart attachmentPart = new MimeBodyPart();
            File file = new File(attachmentPath);
            if (file.exists()) {
                attachmentPart.attachFile(file);
            } else {
                System.out.println("Attachment file not found: " + attachmentPath);
                return;
            }

            // Multipart (body + attachment)
            MimeMultipart mimeMultipart = new MimeMultipart();
            mimeMultipart.addBodyPart(mimeBodyPart);
            mimeMultipart.addBodyPart(attachmentPart);

            message.setContent(mimeMultipart);

            // Send email
            Transport.send(message);
            System.out.println("Email sent successfully to " + recipientEmail);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
