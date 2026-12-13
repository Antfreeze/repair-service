package com.example.repair.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "summary")
public class SummaryProperties {

    private Duration timeout;
    private String partsUrl;
    private String deliveryUrl;

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public String getPartsUrl() {
        return partsUrl;
    }

    public void setPartsUrl(String partsUrl) {
        this.partsUrl = partsUrl;
    }

    public String getDeliveryUrl() {
        return deliveryUrl;
    }

    public void setDeliveryUrl(String deliveryUrl) {
        this.deliveryUrl = deliveryUrl;
    }
}
