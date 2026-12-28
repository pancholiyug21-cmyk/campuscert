package com.campuscert.campuscert.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;

/**
 * In production the app runs behind CloudFront (https) → nginx (http) → Spring.
 * Spring only sees the internal http request, so this filter makes every request
 * report the PUBLIC address from app.base-url (scheme, host, port).
 * Only active with the "prod" profile; your laptop is unaffected.
 */
@Component
@Profile("prod")
@Order(Ordered.HIGHEST_PRECEDENCE) // runs before Spring Security
public class PublicUrlFilter extends OncePerRequestFilter {

    private final String scheme;
    private final String host;
    private final int port;

    public PublicUrlFilter(@Value("${app.base-url}") String baseUrl) {
        URI uri = URI.create(baseUrl);
        this.scheme = uri.getScheme();
        this.host = uri.getHost();
        this.port = uri.getPort() != -1 ? uri.getPort()
                : ("https".equals(scheme) ? 443 : 80);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        HttpServletRequest publicRequest = new HttpServletRequestWrapper(request) {
            @Override public String getScheme()     { return scheme; }
            @Override public boolean isSecure()     { return "https".equals(scheme); }
            @Override public String getServerName() { return host; }
            @Override public int getServerPort()    { return port; }

            @Override
            public StringBuffer getRequestURL() {
                StringBuffer url = new StringBuffer(scheme).append("://").append(host);
                boolean defaultPort = ("https".equals(scheme) && port == 443)
                        || ("http".equals(scheme) && port == 80);
                if (!defaultPort) {
                    url.append(':').append(port);
                }
                return url.append(getRequestURI());
            }
        };

        chain.doFilter(publicRequest, response);
    }
}