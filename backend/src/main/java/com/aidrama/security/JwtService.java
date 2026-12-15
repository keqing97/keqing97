package com.aidrama.security;

import com.aidrama.entity.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量 JWT 实现（HS256），避免引入额外依赖。
 * 载荷包含 sub / username / role / iat / exp，服务端无状态校验签名与过期时间。
 */
@Service
public class JwtService {

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private final byte[] secret;
    private final long expireSeconds;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expire-hours:168}") long expireHours) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expireSeconds = expireHours * 3600;
    }

    public String generate(AuthUser user) {
        long now = System.currentTimeMillis() / 1000;
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payload = String.format(
                "{\"sub\":\"%d\",\"username\":\"%s\",\"role\":\"%s\",\"iat\":%d,\"exp\":%d}",
                user.id(), escape(user.username()), user.role().name(), now, now + expireSeconds);
        String content = encode(header) + "." + encode(payload);
        return content + "." + sign(content);
    }

    public Optional<AuthUser> parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return Optional.empty();
            }
            String expected = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }
            String payload = new String(DECODER.decode(parts[1]), StandardCharsets.UTF_8);
            long exp = Long.parseLong(claim(payload, "exp"));
            if (System.currentTimeMillis() / 1000 >= exp) {
                return Optional.empty();
            }
            return Optional.of(new AuthUser(
                    Long.parseLong(claim(payload, "sub")),
                    claim(payload, "username"),
                    Role.valueOf(claim(payload, "role"))));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return ENCODER.encodeToString(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("JWT 签名失败", ex);
        }
    }

    private String encode(String text) {
        return ENCODER.encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private String claim(String json, String key) {
        Matcher matcher = Pattern.compile("\"" + key + "\":\"?([^\",}]+)\"?").matcher(json);
        if (!matcher.find()) {
            throw new IllegalArgumentException("JWT 缺少字段：" + key);
        }
        return matcher.group(1);
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
