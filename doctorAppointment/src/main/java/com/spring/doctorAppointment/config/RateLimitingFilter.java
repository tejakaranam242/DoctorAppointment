package com.spring.doctorAppointment.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter implements Filter {
    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    public Bucket createNewBucket(){
        return Bucket.builder().
                addLimit(Bandwidth.classic(5, Refill.intervally(5, Duration.ofMinutes(1))))
                .build();
    }

    public Bucket resolveBucket(String ip){
        return cache.computeIfAbsent(ip, k -> createNewBucket());
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest req =  (HttpServletRequest) servletRequest;
        HttpServletResponse  res =  (HttpServletResponse) servletResponse;
        String uri = req.getRequestURI();
        if(uri.equals("/addPatient") || uri.equals("/addDoctor") || uri.equals("/login")){ // rate limiting for a particular uri
            String ip = req.getRemoteAddr();
            Bucket bucket = resolveBucket(ip);
            if(bucket.tryConsume(1)){
                filterChain.doFilter(servletRequest,servletResponse);
            }
            else{
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                res.getWriter().write("Too many requests try again later");
            }
        }
        else{
            filterChain.doFilter(servletRequest,servletResponse);
        }
    }
}
