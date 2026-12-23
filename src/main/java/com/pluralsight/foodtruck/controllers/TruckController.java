package com.pluralsight.foodtruck.controllers;

import com.pluralsight.foodtruck.models.MenuItem;
import com.pluralsight.foodtruck.models.Truck;
import com.pluralsight.foodtruck.service.TruckService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

// Receives every request for /trucks and decides the answer.
@RestController
@RequestMapping("/trucks")
@CrossOrigin
public class TruckController {
    private final TruckService truckService;

    public TruckController(TruckService truckService) {
        this.truckService = truckService;
    }

    // GET /trucks
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Truck> getAll(@RequestParam(required = false) String name,
                              @RequestParam(required = false) String city,
                              @RequestParam(required = false) String foodType,
                              @RequestParam(required = false) String description) {
        return truckService.search(name, city, foodType, description);
    }

    // GET /trucks/2
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public Truck getById(@PathVariable int id) {
        Truck truck = truckService.getById(id);
        if (truck == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No truck with id " + id);
        }
        return truck;
    }

    // GET /trucks/1/menu-items and GET /trucks/1/menu-items?maxPrice=10
    @GetMapping("/{id}/menu-items")
    @PreAuthorize("permitAll()")
    public List<MenuItem> getMenu(@PathVariable int id,
                                  @RequestParam(required = false) BigDecimal maxPrice) {
        if (truckService.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No truck with id " + id);
        }
        return truckService.getMenu(id, maxPrice);
    }

    // POST /trucks
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Truck> create(@RequestBody Truck truck) {
        if (truck.getName().isBlank() || truck.getCity().isBlank() || truck.getFoodType().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Truck must have name, city, and food type.");
        }

        List<Truck> repeated = truckService.search(truck.getName(), truck.getCity(), null, null);

        for (Truck truckItem : repeated) {
            System.out.println(truckItem.getName() + " " + truckItem.getCity());
        }

        if (!repeated.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Truck already exists.");
        }

        Truck saved = truckService.create(truck);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved); // already resolved bug
    }

    // PUT /trucks/2
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Truck update(@PathVariable int id, @RequestBody Truck truck) {
        Truck updated = truckService.update(id, truck);
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No truck with id " + id);
        }
        return updated;
    }

    // DELETE /trucks/2
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (truckService.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No truck with id " + id);
        }
        truckService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
