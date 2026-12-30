// ==========================================================================
// BUS & OPERATOR BUSINESS SERVICE
// Manages fleet inventory, seat auto-generation, operators, and amenities
// ==========================================================================
package com.busreservation.bus.service;

import com.busreservation.bus.dto.BusRequest;
import com.busreservation.bus.dto.OperatorRequest;
import com.busreservation.bus.exception.ResourceNotFoundException;
import com.busreservation.bus.model.Amenity;
import com.busreservation.bus.model.Bus;
import com.busreservation.bus.model.Operator;
import com.busreservation.bus.model.Seat;
import com.busreservation.bus.repository.AmenityRepository;
import com.busreservation.bus.repository.BusRepository;
import com.busreservation.bus.repository.OperatorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
public class BusService {

    private final BusRepository busRepository;
    private final OperatorRepository operatorRepository;
    private final AmenityRepository amenityRepository;

    public BusService(
            BusRepository busRepository,
            OperatorRepository operatorRepository,
            AmenityRepository amenityRepository
    ) {
        this.busRepository = busRepository;
        this.operatorRepository = operatorRepository;
        this.amenityRepository = amenityRepository;
    }

    // Operator operations
    public List<Operator> getAllOperators() {
        return operatorRepository.findAll();
    }

    public Operator getOperatorById(Long id) {
        return operatorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Operator not found with id: " + id));
    }

    @Transactional
    public Operator createOperator(OperatorRequest request) {
        if (operatorRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new IllegalArgumentException("Operator already exists: " + request.getName());
        }
        Operator operator = new Operator();
        operator.setName(request.getName().trim());
        operator.setContactEmail(request.getContactEmail().trim());
        operator.setContactPhone(request.getContactPhone().trim());
        operator.setRating(request.getRating() != null ? request.getRating() : BigDecimal.valueOf(4.20));
        operator.setActive(true);
        return operatorRepository.save(operator);
    }

    @Transactional
    public Operator updateOperator(Long id, OperatorRequest request) {
        Operator operator = getOperatorById(id);
        operator.setName(request.getName().trim());
        operator.setContactEmail(request.getContactEmail().trim());
        operator.setContactPhone(request.getContactPhone().trim());
        if (request.getRating() != null) {
            operator.setRating(request.getRating());
        }
        return operatorRepository.save(operator);
    }

    // Amenity list
    public List<Amenity> getAllAmenities() {
        return amenityRepository.findAll();
    }

    // Bus operations
    public Page<Bus> getAllBuses(String search, String busType, int page, int size, String sortBy, String direction) {
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        if (search != null && !search.isBlank()) {
            return busRepository.searchBuses(search.trim(), pageable);
        }
        if (busType != null && !busType.isBlank()) {
            return busRepository.findByBusTypeContainingIgnoreCase(busType.trim(), pageable);
        }
        return busRepository.findAll(pageable);
    }

    public List<Bus> getAllBusesList() {
        return busRepository.findAll();
    }

    public Bus getBusById(Long id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bus not found with id: " + id));
    }

    @Transactional
    public Bus createBus(BusRequest request) {
        String normalizedNumber = request.getBusNumber().trim().toUpperCase();
        if (busRepository.existsByBusNumberIgnoreCase(normalizedNumber)) {
            throw new IllegalArgumentException("Bus number already exists: " + normalizedNumber);
        }
        Operator operator = getOperatorById(request.getOperatorId());
        Bus bus = new Bus();
        bus.setBusNumber(normalizedNumber);
        bus.setBusName(request.getBusName().trim());
        bus.setBusType(request.getBusType().trim());
        bus.setTotalSeats(request.getTotalSeats());
        bus.setOperator(operator);
        bus.setActive(true);
        if (request.getAmenityNames() != null && !request.getAmenityNames().isEmpty()) {
            bus.setAmenities(new HashSet<>(amenityRepository.findByNameIn(request.getAmenityNames())));
        }
        // Generate realistic seat layout matching bus type
        bus.setSeats(generateSeatLayout(bus, request.getBusType(), request.getTotalSeats()));
        return busRepository.save(bus);
    }

    @Transactional
    public Bus updateBus(Long id, BusRequest request) {
        Bus bus = getBusById(id);
        Operator operator = getOperatorById(request.getOperatorId());
        bus.setBusNumber(request.getBusNumber().trim().toUpperCase());
        bus.setBusName(request.getBusName().trim());
        bus.setBusType(request.getBusType().trim());
        bus.setOperator(operator);
        if (request.getAmenityNames() != null) {
            bus.setAmenities(new HashSet<>(amenityRepository.findByNameIn(request.getAmenityNames())));
        }
        return busRepository.save(bus);
    }

    @Transactional
    public void deleteBus(Long id) {
        Bus bus = getBusById(id);
        busRepository.delete(bus);
    }

    // Generate Sleeper (Lower/Upper) or Seater (A1..D10) seat numbers
    public List<Seat> generateSeatLayout(Bus bus, String busType, int totalSeats) {
        List<Seat> seats = new ArrayList<>();
        boolean isSleeper = busType != null && busType.toUpperCase().contains("SLEEPER")
                && !busType.toUpperCase().contains("SEMI");

        if (isSleeper) {
            int lowerCount = totalSeats / 2;
            for (int i = 1; i <= lowerCount; i++) {
                Seat seat = new Seat();
                seat.setBus(bus);
                seat.setSeatNumber(String.format("L%02d", i));
                seat.setSeatType("SLEEPER");
                seat.setDeck("LOWER");
                seat.setPriceMultiplier(i % 3 == 1 ? BigDecimal.valueOf(1.10) : BigDecimal.ONE);
                seats.add(seat);
            }
            for (int i = 1; i <= (totalSeats - lowerCount); i++) {
                Seat seat = new Seat();
                seat.setBus(bus);
                seat.setSeatNumber(String.format("U%02d", i));
                seat.setSeatType("SLEEPER");
                seat.setDeck("UPPER");
                seat.setPriceMultiplier(BigDecimal.valueOf(0.95));
                seats.add(seat);
            }
        } else {
            String[] columns = {"A", "B", "C", "D"};
            int created = 0;
            int row = 1;
            while (created < totalSeats) {
                for (String col : columns) {
                    if (created >= totalSeats) {
                        break;
                    }
                    Seat seat = new Seat();
                    seat.setBus(bus);
                    seat.setSeatNumber(row + col);
                    seat.setSeatType("SEATER");
                    seat.setDeck("LOWER");
                    boolean isWindow = "A".equals(col) || "D".equals(col);
                    seat.setPriceMultiplier(isWindow ? BigDecimal.valueOf(1.05) : BigDecimal.ONE);
                    seats.add(seat);
                    created++;
                }
                row++;
            }
        }
        return seats;
    }
}
