package dev.ivanvoloshyn.theraflowapi.reservationsystem;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentSlotRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentSlotResponse;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.model.AppointmentSlot;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface AppointmentSlotMapper {

    @Mapping(target = "therapist", ignore = true)
    AppointmentSlot toAppointmentSlot(AppointmentSlotRequest request);

    AppointmentSlotResponse toResponse(AppointmentSlot appointmentSlot);
}
