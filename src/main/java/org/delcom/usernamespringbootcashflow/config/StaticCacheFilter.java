package org.delcom.usernamespringbootcashflow.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Cache panjang untuk aset berfingerprint (bundle Vaadin /VAADIN/build/** dan css/js ber-?v=hash).
 */
@Component
public class StaticCacheFilter extends OncePerRequestFilter {

    private static final String LONG_CACHE = "public, max-age=31536000, immutable";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!isFingerprinted(request)) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader("Cache-Control", LONG_CACHE);
        // cegah handler statis menimpa header Cache-Control yang sudah kita set
        chain.doFilter(request, new HttpServletResponseWrapper(response) {
            @Override
            public void setHeader(String name, String value) {
                if (!"Cache-Control".equalsIgnoreCase(name)) {
                    super.setHeader(name, value);
                }
            }

            @Override
            public void addHeader(String name, String value) {
                if (!"Cache-Control".equalsIgnoreCase(name)) {
                    super.addHeader(name, value);
                }
            }
        });
    }

    static boolean isFingerprinted(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/VAADIN/build/")
                || (request.getParameter("v") != null && (path.endsWith(".css") || path.endsWith(".js")));
    }
}