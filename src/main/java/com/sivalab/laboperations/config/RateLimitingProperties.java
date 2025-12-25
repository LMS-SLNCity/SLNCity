package com.sivalab.laboperations.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "rate-limits")
public class RateLimitingProperties {

    private EndpointLimit defaultLimit;
    private Map<String,EndpointLimit> endPoints = new HashMap<>();
    public Map<String, EndpointLimit> getEndpoints() {
        return endPoints;
    }

    public void setEndpoints(Map<String, EndpointLimit> endpoints) {
        this.endPoints = endpoints;
    }

    public EndpointLimit getDefaultLimit(){
        return defaultLimit;
    }

    public void setDefaultLimit(){
        this.defaultLimit = defaultLimit;
    }

    public static class EndpointLimit{
        private int limit;
        private int windowSeconds;
        public int getLimit(){
            return limit;
        }

        public void setLimit(int limit ){
            this.limit = limit;
        }

        public int getWindowSeconds(){
            return windowSeconds;
        }
        public void setWindowSeconds(int windowSeconds){
            this.windowSeconds = windowSeconds;
        }
    }
}
