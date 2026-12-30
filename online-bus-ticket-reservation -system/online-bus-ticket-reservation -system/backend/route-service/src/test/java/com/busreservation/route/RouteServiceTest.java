// ==========================================================================
// ROUTE SERVICE UNIT TESTS (JUnit 5 + Mockito)
// ==========================================================================
package com.busreservation.route;

import com.busreservation.route.client.BusServiceClient;
import com.busreservation.route.model.Schedule;
import com.busreservation.route.repository.RouteRepository;
import com.busreservation.route.repository.ScheduleRepository;
import com.busreservation.route.service.RouteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

    @Mock
    private RouteRepository routeRepository;

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    private BusServiceClient busServiceClient;

    @InjectMocks
    private RouteService routeService;

    @Test
    void reserveSeatsDecrementsAvailableSeats() {
        Schedule schedule = new Schedule();
        schedule.setId(5L);
        schedule.setTotalSeats(30);
        schedule.setAvailableSeats(10);

        when(scheduleRepository.findById(5L)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.save(any(Schedule.class))).thenAnswer(inv -> inv.getArgument(0));

        Schedule updated = routeService.reserveSeats(5L, 2);
        assertEquals(8, updated.getAvailableSeats());
        verify(scheduleRepository, times(1)).save(schedule);
    }

    @Test
    void reserveSeatsThrowsWhenInsufficient() {
        Schedule schedule = new Schedule();
        schedule.setId(5L);
        schedule.setTotalSeats(30);
        schedule.setAvailableSeats(1);

        when(scheduleRepository.findById(5L)).thenReturn(Optional.of(schedule));

        assertThrows(IllegalStateException.class, () -> routeService.reserveSeats(5L, 3));
    }

    @Test
    void releaseSeatsDoesNotExceedTotal() {
        Schedule schedule = new Schedule();
        schedule.setId(5L);
        schedule.setTotalSeats(30);
        schedule.setAvailableSeats(29);

        when(scheduleRepository.findById(5L)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.save(any(Schedule.class))).thenAnswer(inv -> inv.getArgument(0));

        Schedule updated = routeService.releaseSeats(5L, 5);
        assertEquals(30, updated.getAvailableSeats());
    }
}
