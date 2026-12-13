package com.example.repair.config;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SlaPropertiesTest {

    @Test
    void acceptsValidDurations() {
        SlaProperties properties = new SlaProperties();
        properties.setNormal(Duration.ofHours(48));
        properties.setUrgent(Duration.ofHours(8));

        assertDoesNotThrow(properties::afterPropertiesSet);
    }

    @Test
    void rejectsMissingDurations() {
        SlaProperties properties = new SlaProperties();
        properties.setUrgent(Duration.ofHours(8));
        assertThrows(IllegalStateException.class, properties::afterPropertiesSet);

        SlaProperties second = new SlaProperties();
        second.setNormal(Duration.ofHours(48));
        assertThrows(IllegalStateException.class, second::afterPropertiesSet);
    }

    @Test
    void rejectsNonPositiveDurations() {
        SlaProperties zero = new SlaProperties();
        zero.setNormal(Duration.ofHours(48));
        zero.setUrgent(Duration.ZERO);
        assertThrows(IllegalStateException.class, zero::afterPropertiesSet);

        SlaProperties negative = new SlaProperties();
        negative.setNormal(Duration.ofHours(-1));
        negative.setUrgent(Duration.ofHours(8));
        assertThrows(IllegalStateException.class, negative::afterPropertiesSet);
    }

    @Test
    void rejectsUrgentNotLessThanNormal() {
        SlaProperties equal = new SlaProperties();
        equal.setNormal(Duration.ofHours(8));
        equal.setUrgent(Duration.ofHours(8));
        assertThrows(IllegalStateException.class, equal::afterPropertiesSet);

        SlaProperties greater = new SlaProperties();
        greater.setNormal(Duration.ofHours(8));
        greater.setUrgent(Duration.ofHours(48));
        assertThrows(IllegalStateException.class, greater::afterPropertiesSet);
    }
}
