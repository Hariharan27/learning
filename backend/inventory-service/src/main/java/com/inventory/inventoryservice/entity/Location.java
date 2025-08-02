package com.inventory.inventoryservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "locations")
@EntityListeners(AuditingEntityListener.class)
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Location name is required")
    @Size(min = 2, max = 100, message = "Location name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(name = "description")
    private String description;

    @NotBlank(message = "Location code is required")
    @Size(min = 2, max = 20, message = "Location code must be between 2 and 20 characters")
    @Column(name = "location_code", unique = true, nullable = false)
    private String locationCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_location_id")
    private Location parentLocation;

    @OneToMany(mappedBy = "parentLocation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Location> subLocations = new ArrayList<>();

    @OneToMany(mappedBy = "location", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<InventoryItem> inventoryItems = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "location_type", nullable = false)
    private LocationType locationType = LocationType.WAREHOUSE;

    @Size(max = 200, message = "Address must not exceed 200 characters")
    @Column(name = "address")
    private String address;

    @Size(max = 100, message = "City must not exceed 100 characters")
    @Column(name = "city")
    private String city;

    @Size(max = 100, message = "State must not exceed 100 characters")
    @Column(name = "state")
    private String state;

    @Size(max = 20, message = "Postal code must not exceed 20 characters")
    @Column(name = "postal_code")
    private String postalCode;

    @Size(max = 100, message = "Country must not exceed 100 characters")
    @Column(name = "country")
    private String country;

    @Column(name = "capacity")
    private Integer capacity;

    @Column(name = "current_utilization")
    private Integer currentUtilization = 0;

    @Column(name = "temperature_min")
    private Double temperatureMin;

    @Column(name = "temperature_max")
    private Double temperatureMax;

    @Column(name = "humidity_min")
    private Double humidityMin;

    @Column(name = "humidity_max")
    private Double humidityMax;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public Location() {}

    public Location(String name, String locationCode, LocationType locationType) {
        this.name = name;
        this.locationCode = locationCode;
        this.locationType = locationType;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public Location getParentLocation() {
        return parentLocation;
    }

    public void setParentLocation(Location parentLocation) {
        this.parentLocation = parentLocation;
    }

    public List<Location> getSubLocations() {
        return subLocations;
    }

    public void setSubLocations(List<Location> subLocations) {
        this.subLocations = subLocations;
    }

    public List<InventoryItem> getInventoryItems() {
        return inventoryItems;
    }

    public void setInventoryItems(List<InventoryItem> inventoryItems) {
        this.inventoryItems = inventoryItems;
    }

    public LocationType getLocationType() {
        return locationType;
    }

    public void setLocationType(LocationType locationType) {
        this.locationType = locationType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getCurrentUtilization() {
        return currentUtilization;
    }

    public void setCurrentUtilization(Integer currentUtilization) {
        this.currentUtilization = currentUtilization;
    }

    public Double getTemperatureMin() {
        return temperatureMin;
    }

    public void setTemperatureMin(Double temperatureMin) {
        this.temperatureMin = temperatureMin;
    }

    public Double getTemperatureMax() {
        return temperatureMax;
    }

    public void setTemperatureMax(Double temperatureMax) {
        this.temperatureMax = temperatureMax;
    }

    public Double getHumidityMin() {
        return humidityMin;
    }

    public void setHumidityMin(Double humidityMin) {
        this.humidityMin = humidityMin;
    }

    public Double getHumidityMax() {
        return humidityMax;
    }

    public void setHumidityMax(Double humidityMax) {
        this.humidityMax = humidityMax;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Business methods
    public boolean isRootLocation() {
        return parentLocation == null;
    }

    public boolean hasSubLocations() {
        return subLocations != null && !subLocations.isEmpty();
    }

    public boolean hasInventoryItems() {
        return inventoryItems != null && !inventoryItems.isEmpty();
    }

    public void addSubLocation(Location subLocation) {
        if (subLocations == null) {
            subLocations = new ArrayList<>();
        }
        subLocations.add(subLocation);
        subLocation.setParentLocation(this);
    }

    public void removeSubLocation(Location subLocation) {
        if (subLocations != null) {
            subLocations.remove(subLocation);
            subLocation.setParentLocation(null);
        }
    }

    public String getFullAddress() {
        StringBuilder address = new StringBuilder();
        if (this.address != null && !this.address.isEmpty()) {
            address.append(this.address);
        }
        if (city != null && !city.isEmpty()) {
            if (address.length() > 0) address.append(", ");
            address.append(city);
        }
        if (state != null && !state.isEmpty()) {
            if (address.length() > 0) address.append(", ");
            address.append(state);
        }
        if (postalCode != null && !postalCode.isEmpty()) {
            if (address.length() > 0) address.append(" ");
            address.append(postalCode);
        }
        if (country != null && !country.isEmpty()) {
            if (address.length() > 0) address.append(", ");
            address.append(country);
        }
        return address.toString();
    }

    public boolean isWarehouse() {
        return LocationType.WAREHOUSE.equals(locationType);
    }

    public boolean isStore() {
        return LocationType.STORE.equals(locationType);
    }

    public boolean isDistributionCenter() {
        return LocationType.DISTRIBUTION_CENTER.equals(locationType);
    }

    public boolean isColdStorage() {
        return LocationType.COLD_STORAGE.equals(locationType);
    }

    public double getUtilizationPercentage() {
        if (capacity != null && capacity > 0) {
            return (double) currentUtilization / capacity * 100;
        }
        return 0.0;
    }

    public boolean isAtCapacity() {
        return capacity != null && currentUtilization >= capacity;
    }

    public boolean hasAvailableCapacity() {
        return capacity == null || currentUtilization < capacity;
    }

    public void activate() {
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public int getInventoryItemCount() {
        return inventoryItems != null ? inventoryItems.size() : 0;
    }

    public int getSubLocationCount() {
        return subLocations != null ? subLocations.size() : 0;
    }

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return Objects.equals(id, location.id) && Objects.equals(locationCode, location.locationCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, locationCode);
    }

    @Override
    public String toString() {
        return "Location{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", locationCode='" + locationCode + '\'' +
                ", locationType=" + locationType +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }

    // Builder pattern
    public static class Builder {
        private String name;
        private String description;
        private String locationCode;
        private Location parentLocation;
        private LocationType locationType = LocationType.WAREHOUSE;
        private String address;
        private String city;
        private String state;
        private String postalCode;
        private String country;
        private Integer capacity;
        private Integer currentUtilization = 0;
        private Double temperatureMin;
        private Double temperatureMax;
        private Double humidityMin;
        private Double humidityMax;
        private Boolean isActive = true;
        private Integer sortOrder = 0;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder locationCode(String locationCode) {
            this.locationCode = locationCode;
            return this;
        }

        public Builder parentLocation(Location parentLocation) {
            this.parentLocation = parentLocation;
            return this;
        }

        public Builder locationType(LocationType locationType) {
            this.locationType = locationType;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public Builder state(String state) {
            this.state = state;
            return this;
        }

        public Builder postalCode(String postalCode) {
            this.postalCode = postalCode;
            return this;
        }

        public Builder country(String country) {
            this.country = country;
            return this;
        }

        public Builder capacity(Integer capacity) {
            this.capacity = capacity;
            return this;
        }

        public Builder currentUtilization(Integer currentUtilization) {
            this.currentUtilization = currentUtilization;
            return this;
        }

        public Builder temperatureMin(Double temperatureMin) {
            this.temperatureMin = temperatureMin;
            return this;
        }

        public Builder temperatureMax(Double temperatureMax) {
            this.temperatureMax = temperatureMax;
            return this;
        }

        public Builder humidityMin(Double humidityMin) {
            this.humidityMin = humidityMin;
            return this;
        }

        public Builder humidityMax(Double humidityMax) {
            this.humidityMax = humidityMax;
            return this;
        }

        public Builder isActive(Boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        public Builder sortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
            return this;
        }

        public Location build() {
            return new Location(name, locationCode, locationType);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
} 