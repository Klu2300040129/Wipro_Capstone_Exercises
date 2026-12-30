// ==========================================================================
// TRAVEL PREFERENCE ENTITY (Many-to-Many with Passenger)
// ==========================================================================
package com.busreservation.passenger.model;

import jakarta.persistence.*;

@Entity
@Table(name = "travel_preferences")
public class TravelPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 80)
    private String label;

    public TravelPreference() {}

    public TravelPreference(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}
