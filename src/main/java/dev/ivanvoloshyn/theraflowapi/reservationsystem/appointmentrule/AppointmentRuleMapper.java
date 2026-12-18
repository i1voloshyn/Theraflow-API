package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.dto.AppointmentRuleRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.dto.AppointmentRuleResponse;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.model.AppointmentRule;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface AppointmentRuleMapper {

    @Mapping(target = "therapist", ignore = true)
    AppointmentRule toAppointmentRule(AppointmentRuleRequest request);

    AppointmentRuleResponse toResponse(AppointmentRule appointmentRule);
}
