package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.DailyAvailabilityWindow;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.model.AvailabilityRule;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface AvailabilityRuleMapper {

    @Mapping(target = "lunchStartTime", source = "lunch.start")
    @Mapping(target = "lunchEndTime", source = "lunch.end")
    @Mapping(target = "dayOfWeek",source = "day")
    @Mapping(target = "therapist", ignore = true)
    AvailabilityRule toEntity(DailyAvailabilityWindow window);

    List<AvailabilityRule> toEntities(List<DailyAvailabilityWindow> request);
}
