package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.EnumMap;

@Service
public class AvailabilityRuleService {

    private EnumMap<DayOfWeek, WeeklyAvailabilityRequest> testMap;

    void testFun(WeeklyAvailabilityRequest request) {
        DayOfWeek monday = DayOfWeek.MONDAY;
      //  testMap.put(monday, new WeeklyAvailabilityRequest());
    }


}
