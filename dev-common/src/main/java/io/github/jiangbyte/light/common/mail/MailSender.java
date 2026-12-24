package io.github.jiangbyte.light.common.mail;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.cache.appcfg.AppConfigService;
import io.github.jiangbyte.light.common.core.exception.BizException;
import jakarta.mail.internet.MimeMessage;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;

/**
 * 邮件投递：按 sys_config 热读 mail.*；stub 仅记脱敏日志，smtp 走真实通道。
 */
@Slf4j
@RequiredArgsConstructor
public class MailSender {

    private final AppConfigService appConfig;

    /**
     * 发送纯文本邮件。远程失败记错误日志并抛业务错误。
     */
    public void sendText(String scene, String to, String subject, String body) {
        // 1. 入参判空
        String email = StrUtil.trimToEmpty(to);
        if (email.isEmpty()) {
            throw BizException.badRequest("收件邮箱不能为空");
        }
        // 2. 读取通道模式
        String mode = StrUtil.blankToDefault(appConfig.getString("mail.mode", "stub"), "stub").trim();
        String masked = maskEmail(email);
        if ("stub".equalsIgnoreCase(mode)) {
            log.info("邮件已投递(stub) scene={} email={}", scene, masked);
            log.debug("邮件 stub 正文 scene={} email={} body={}", scene, masked, body);
            return;
        }
        if (!"smtp".equalsIgnoreCase(mode)) {
            throw BizException.badRequest("不支持的邮件通道");
        }
        // 3. smtp 须配齐主机与发件人
        String host = StrUtil.trimToEmpty(appConfig.getString("mail.host", ""));
        String from = StrUtil.trimToEmpty(appConfig.getString("mail.from", ""));
        if (host.isEmpty() || from.isEmpty()) {
            throw BizException.badRequest("邮件通道未配置");
        }
        // 4. 按当前配置构建发送器并投递（不缓存密钥到日志）
        try {
            JavaMailSenderImpl sender = buildSender(host);
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(email);
            helper.setSubject(StrUtil.blankToDefault(subject, "通知"));
            helper.setText(StrUtil.blankToDefault(body, ""), false);
            sender.send(message);
            log.info("邮件已投递 scene={} email={}", scene, masked);
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("邮件投递失败 scene={} email={} reason={}", scene, masked, ex.getMessage(), ex);
            throw BizException.system("邮件发送失败，请稍后重试");
        }
    }

    /**
     * 发送邮箱验证码。
     */
    public void sendOtp(String scene, String email, String code) {
        sendText(scene, email, "验证码", "您的验证码是 " + code + "，请勿泄露给他人。");
    }

    /**
     * 发送找回密码链接。
     */
    public void sendResetLink(String email, String resetUrl) {
        sendText("reset_password", email, "重置密码", "请打开以下链接重置密码（请勿转发）：\n" + resetUrl);
    }

    private JavaMailSenderImpl buildSender(String host) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        int port = appConfig.getInt("mail.port", 465);
        sender.setPort(Math.min(Math.max(port, 1), 65535));
        String username = StrUtil.trimToEmpty(appConfig.getString("mail.username", ""));
        String password = StrUtil.trimToEmpty(appConfig.getString("mail.password", ""));
        if (!username.isEmpty()) {
            sender.setUsername(username);
            sender.setPassword(password);
        }
        Properties props = sender.getJavaMailProperties();
        props.put("mail.smtp.auth", username.isEmpty() ? "false" : "true");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");
        boolean ssl = appConfig.getBool("mail.ssl", true);
        if (ssl) {
            props.put("mail.smtp.ssl.enable", "true");
        } else {
            props.put("mail.smtp.starttls.enable", "true");
        }
        return sender;
    }

    /**
     * 邮箱脱敏：保留首字符与域名。
     */
    public static String maskEmail(String email) {
        String raw = StrUtil.trimToEmpty(email);
        int at = raw.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        return raw.charAt(0) + "***" + raw.substring(at);
    }
}
