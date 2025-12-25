package com.sivalab.laboperations.filter;

import com.sivalab.laboperations.config.RateLimitingProperties;
import com.sivalab.laboperations.service.RedisRateLimiter;
import com.sivalab.laboperations.util.RatelimitResult;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {
    private final RedisRateLimiter rateLimiter;
    private final RateLimitingProperties properties;


    public RateLimitingFilter(RedisRateLimiter rateLimiter, RateLimitingProperties properties){
        this.rateLimiter = rateLimiter;
        this.properties = properties;
    }

    @Override
    protected  void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain)
    throws ServletException, IOException {

        String key = request.getMethod() + ":" + request.getRequestURI();
        String normalizedKey = normalizeKey(key);

        RateLimitingProperties.EndpointLimit limitConfig = properties.getEndpoints().getOrDefault(normalizedKey,properties.getDefaultLimit());


        if(limitConfig!= null){
            String clientIp = request.getRemoteAddr();
            String redisKey = "rate_limit: "+ clientIp + ":" + normalizedKey;

            RatelimitResult   result = rateLimiter.checkRatelimit(redisKey, limitConfig.getLimit(), limitConfig.getWindowSeconds());
            response.setHeader("X-Ratelimit-Limit", String.valueOf(result.limit()));
            response.setHeader("X-Ratelimit-Remaining", String.valueOf(result.remaining()));
            response.setHeader("X-Ratelimit-Reset", String.valueOf(result.restEpochSeconds()));

            if(!result.allowed()){
                long retryAfter = result.restEpochSeconds()- (System.currentTimeMillis()/1000);

                response.setHeader("Retry-After",String.valueOf(Math.max(0,retryAfter)));
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write(
                        "{\"error\":\"Too many requests\"}"
                );
                return;
            }


        }
        filterChain.doFilter(request,response);
    }
    private String normalizeKey(String key) {
        return key.replaceAll("[^A-Za-z0-9]", "");
    }
}
