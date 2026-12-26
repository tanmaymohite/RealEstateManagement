
package com.realestate.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.entity.Location;
import com.realestate.repository.LocationRepository;
import com.realestate.repository.PropertyRepository;

@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final PropertyRepository propertyRepository;

    public LocationService(
            LocationRepository locationRepository,
            PropertyRepository propertyRepository) {

        this.locationRepository = locationRepository;
        this.propertyRepository = propertyRepository;
    }

    // Get all locations
    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }

    // Get only active cities
    public List<Location> getActiveCities() {
        return locationRepository.findByParentIsNullAndActiveTrue();
    }

    // Get areas belonging to a particular city
    public List<Location> getAreasByCity(Long cityId) {
        return locationRepository.findByParentId(cityId);
    }

    // Get only active areas, including their parent city
    public List<Location> getActiveAreas() {
        return locationRepository.findByActiveTrueAndParentIsNotNull();
    }

    // Get location by ID
    public Location getLocationById(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Location not found."));
    }

    // Create a city or an area
    public Location createLocation(String name, Long parentId) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Location name cannot be empty.");
        }

        name = name.trim();

        Location parent = null;

        if (parentId != null) {

            parent = getLocationById(parentId);

            if (!parent.isActive()) {
                throw new IllegalArgumentException(
                        "Selected city is inactive.");
            }

            if (parent.getParent() != null) {
                throw new IllegalArgumentException(
                        "An area must belong directly to a city.");
            }
        }

        if (locationRepository.existsByNameIgnoreCaseAndParentId(
                name, parentId)) {

            throw new IllegalArgumentException(
                    "This location already exists.");
        }

        Location location = new Location();

        location.setName(name);
        location.setParent(parent);
        location.setActive(true);

        return locationRepository.save(location);
    }

    // Update location name
    public Location updateLocation(Long id, String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Location name cannot be empty.");
        }

        Location location = getLocationById(id);

        name = name.trim();

        Long parentId = location.getParent() != null
                ? location.getParent().getId()
                : null;

        if (locationRepository.existsByNameIgnoreCaseAndParentId(
                name, parentId)
                && !location.getName().equalsIgnoreCase(name)) {

            throw new IllegalArgumentException(
                    "This location already exists.");
        }

        location.setName(name);

        return locationRepository.save(location);
    }

    // Deactivate a location
    public Location deactivateLocation(Long id) {

        Location location = getLocationById(id);

        location.setActive(false);

        return locationRepository.save(location);
    }

    // Permanently delete an unused location
    @Transactional
    public void deleteLocation(Long id) {

        Location location = getLocationById(id);

        // A city cannot be deleted while it has areas
        if (location.getParent() == null
                && !locationRepository.findByParentId(id).isEmpty()) {

            throw new IllegalArgumentException(
                    "Cannot delete this city because it still has areas. "
                    + "Delete or reassign its areas first.");
        }

        // A location cannot be deleted while properties use it
        if (propertyRepository.existsByLocationId(id)) {

            throw new IllegalArgumentException(
                    "Cannot delete this location because properties "
                    + "are linked to it. Reassign those properties first.");
        }

        locationRepository.delete(location);
    }
}
