package com.banking.transaction.security;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimitFilter extends HttpFilter {

    private static class Window {
        long windowStart;
        int count;
    }

    private final Map<String, Window> clients = new ConcurrentHashMap<>();
    private final int maxRequests;
    private final long windowMs;

    public RateLimitFilter() {
        this.maxRequests = 120; // default
        this.windowMs = 60_000; // 1 minute
    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        String key = req.getRemoteAddr();
        Window w = clients.computeIfAbsent(key, k -> { Window n = new Window(); n.windowStart = Instant.now().toEpochMilli(); n.count = 0; return n; });
        long now = Instant.now().toEpochMilli();
        synchronized (w) {
            if (now - w.windowStart > windowMs) {
                w.windowStart = now;
                w.count = 0;
            }
            w.count++;
            if (w.count > maxRequests) {
                res.setStatus(429);
                res.getWriter().write("Too Many Requests");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
