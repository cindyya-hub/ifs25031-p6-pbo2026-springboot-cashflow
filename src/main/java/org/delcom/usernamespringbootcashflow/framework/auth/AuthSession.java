package org.delcom.usernamespringbootcashflow.framework.auth;

import org.delcom.usernamespringbootcashflow.domain.entity.User;
import org.delcom.usernamespringbootcashflow.domain.repository.IUserRepository;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinServletResponse;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Sesi login: user id disimpan di VaadinSession dan cookie bertanda tangan (HMAC-SHA256)
 * agar sesi bertahan setelah refresh. LOGGED_OUT_KEY mencegah pemulihan sesi setelah logout.
 */
public final class AuthSession {

    private static final String USER_ID_KEY = "cashflow_uid";
    private static final String LOGGED_OUT_KEY = "cashflow_logged_out";
    private static final int MAX_AGE_SECONDS = 8 * 60 * 60;
    private static final byte[] SECRET = loadSecret();

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(LOGGED_OUT_KEY, null);
        session.setAttribute(USER_ID_KEY, user.id());
        writeCookie(sign(user.id()), MAX_AGE_SECONDS);
    }

    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_ID_KEY, null);
        session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        writeCookie("", 0);
    }

    public static Optional<User> currentUser(IUserRepository users) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null || Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            return Optional.empty();
        }
        Object id = session.getAttribute(USER_ID_KEY);
        if (id == null) {
            id = readCookie();
            if (id != null) {
                session.setAttribute(USER_ID_KEY, id);
            }
        }
        return id == null ? Optional.empty() : users.findById((Integer) id);
    }

    private static Integer readCookie() {
        VaadinServletRequest request = VaadinServletRequest.getCurrent();
        if (request == null || request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (USER_ID_KEY.equals(cookie.getName())) {
                return verify(cookie.getValue());
            }
        }
        return null;
    }

    private static void writeCookie(String value, int maxAge) {
        VaadinServletResponse response = VaadinServletResponse.getCurrent();
        if (response == null) {
            return;
        }
        Cookie cookie = new Cookie(USER_ID_KEY, value);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    private static String sign(int id) {
        return id + "." + hmac(String.valueOf(id));
    }

    private static Integer verify(String value) {
        int dot = value == null ? -1 : value.indexOf('.');
        if (dot <= 0) {
            return null;
        }
        String idPart = value.substring(0, dot);
        boolean valid = MessageDigest.isEqual(
                hmac(idPart).getBytes(StandardCharsets.UTF_8),
                value.substring(dot + 1).getBytes(StandardCharsets.UTF_8));
        try {
            return valid ? Integer.valueOf(idPart) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String hmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] loadSecret() {
        String configured = System.getProperty("SESSION_SECRET");
        if (configured == null || configured.isBlank()) {
            configured = System.getenv("SESSION_SECRET");
        }
        if (configured != null && !configured.isBlank()) {
            return configured.getBytes(StandardCharsets.UTF_8);
        }
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        return random;
    }
}
