package com.example.repair.integration;

import com.example.repair.config.SlaProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class InvalidSlaConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(SlaTestConfiguration.class);

    @Test
    void applicationFailsToStartWhenUrgentIsNotLessThanNormal() {
        runner.withPropertyValues("repair.sla.normal=8h", "repair.sla.urgent=8h")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void applicationFailsToStartWhenDurationIsMissing() {
        runner.withPropertyValues("repair.sla.normal=48h")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void applicationFailsToStartWhenDurationIsNotPositive() {
        runner.withPropertyValues("repair.sla.normal=48h", "repair.sla.urgent=0s")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void applicationStartsWithValidDurations() {
        runner.withPropertyValues("repair.sla.normal=48h", "repair.sla.urgent=4h")
                .run(context -> assertThat(context).hasNotFailed());
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(SlaProperties.class)
    static class SlaTestConfiguration {
    }
}
