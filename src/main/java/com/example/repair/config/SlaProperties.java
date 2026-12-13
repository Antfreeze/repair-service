package com.example.repair.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "repair.sla")
public class SlaProperties implements InitializingBean {

    private Duration normal;
    private Duration urgent;

    public Duration getNormal() {
        return normal;
    }

    public void setNormal(Duration normal) {
        this.normal = normal;
    }

    public Duration getUrgent() {
        return urgent;
    }

    public void setUrgent(Duration urgent) {
        this.urgent = urgent;
    }

    @Override
    public void afterPropertiesSet() {
        if (normal == null) {
            throw new IllegalStateException("repair.sla.normal must be configured");
        }
        if (urgent == null) {
            throw new IllegalStateException("repair.sla.urgent must be configured");
        }
        if (normal.isNegative() || normal.isZero()) {
            throw new IllegalStateException("repair.sla.normal must be positive");
        }
        if (urgent.isNegative() || urgent.isZero()) {
            throw new IllegalStateException("repair.sla.urgent must be positive");
        }
        if (urgent.compareTo(normal) >= 0) {
            throw new IllegalStateException("repair.sla.urgent must be less than repair.sla.normal");
        }
    }
}
