// ==========================================================================
// BUS SERVICE UNIT TESTS (JUnit 5 + Mockito)
// ==========================================================================
package com.busreservation.bus;

import com.busreservation.bus.dto.BusRequest;
import com.busreservation.bus.model.Bus;
import com.busreservation.bus.model.Operator;
import com.busreservation.bus.model.Seat;
import com.busreservation.bus.repository.AmenityRepository;
import com.busreservation.bus.repository.BusRepository;
import com.busreservation.bus.repository.OperatorRepository;
import com.busreservation.bus.service.BusService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusServiceTest {

    @Mock
    private BusRepository busRepository;

    @Mock
    private OperatorRepository operatorRepository;

    @Mock
    private AmenityRepository amenityRepository;

    @InjectMocks
    private BusService busService;

    @Test
    void generateSleeperSeatsSplitsLowerAndUpperDecks() {
        Bus bus = new Bus();
        List<Seat> seats = busService.generateSeatLayout(bus, "AC SLEEPER", 30);

        assertEquals(30, seats.size());
        long lowerCount = seats.stream().filter(s -> "LOWER".equals(s.getDeck())).count();
        long upperCount = seats.stream().filter(s -> "UPPER".equals(s.getDeck())).count();
        assertEquals(15, lowerCount);
        assertEquals(15, upperCount);
    }

    @Test
    void createBusGeneratesSeatsAndSaves() {
        Operator op = new Operator();
        op.setId(1L);
        op.setName("Orange Tours");

        BusRequest req = new BusRequest();
        req.setBusNumber("AP16TX9999");
        req.setBusName("Orange Express");
        req.setBusType("AC SEATER");
        req.setTotalSeats(20);
        req.setOperatorId(1L);

        when(busRepository.existsByBusNumberIgnoreCase("AP16TX9999")).thenReturn(false);
        when(operatorRepository.findById(1L)).thenReturn(Optional.of(op));
        when(busRepository.save(any(Bus.class))).thenAnswer(inv -> inv.getArgument(0));

        Bus created = busService.createBus(req);
        assertEquals("AP16TX9999", created.getBusNumber());
        assertEquals(20, created.getSeats().size());
        verify(busRepository, times(1)).save(any(Bus.class));
    }
}
