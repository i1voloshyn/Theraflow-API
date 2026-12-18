package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.Duration;

@Converter
public class DurationMinutesConverter implements AttributeConverter<Duration, Short> {
    @Override
    public Short convertToDatabaseColumn(Duration attribute) {
        if (attribute==null || attribute.isNegative()) {
            throw new IllegalArgumentException();
        }
        return (short) Math.toIntExact(attribute.toMinutes());
    }

    @Override
    public Duration convertToEntityAttribute(Short dbData) {
        return Duration.ofMinutes(dbData);
    }
}
