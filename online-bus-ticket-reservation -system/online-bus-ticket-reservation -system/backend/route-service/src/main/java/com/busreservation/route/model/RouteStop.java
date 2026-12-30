// ==========================================================================
// ROUTE STOP ENTITY (Boarding and Dropping Points)
// ==========================================================================
package com.busreservation.route.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "route_stops")
public class RouteStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    @JsonIgnore
    private Route route;

    @Column(name = "stop_name", nullable = false, length = 120)
    private String stopName;

    @Column(name = "stop_type", nullable = false, length = 20)
    private String stopType;

    @Column(name = "sequence_order", nullable = false)
    private Integer sequenceOrder;

    @Column(name = "offset_minutes", nullable = false)
    private Integer offsetMinutes = 0;

    public RouteStop() {}

    public RouteStop(Route route, String stopName, String stopType, Integer sequenceOrder, Integer offsetMinutes) {
        this.route = route;
        this.stopName = stopName;
        this.stopType = stopType;
        this.sequenceOrder = sequenceOrder;
        this.offsetMinutes = offsetMinutes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Route getRoute() { return route; }
    public void setRoute(Route route) { this.route = route; }
    public String getStopName() { return stopName; }
    public void setStopName(String stopName) { this.stopName = stopName; }
    public String getStopType() { return stopType; }
    public void setStopType(String stopType) { this.stopType = stopType; }
    public Integer getSequenceOrder() { return sequenceOrder; }
    public void setSequenceOrder(Integer sequenceOrder) { this.sequenceOrder = sequenceOrder; }
    public Integer getOffsetMinutes() { return offsetMinutes; }
    public void setOffsetMinutes(Integer offsetMinutes) { this.offsetMinutes = offsetMinutes; }
}
