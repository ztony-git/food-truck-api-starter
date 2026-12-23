package com.pluralsight.foodtruck.controllers;

import com.pluralsight.foodtruck.models.MenuItem;
import com.pluralsight.foodtruck.service.MenuItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.awt.*;
import java.util.List;

// Receives every request for /menu-items and decides the answer.
// Ticket 1: this class is not a controller yet.
// add the annotations to make this a REST controller
// add the annotation to make this controller the endpoint for the url
//     http://localhost:8080/menu-items
// add the annotation to allow requests from another origin
@RestController
@RequestMapping("/menu-items")
@CrossOrigin
public class MenuItemController {
    // a menu item controller depends on the service layer
    private final MenuItemService menuItemService;

    // add a constructor so that Spring hands over the menuItemService
    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    // add the annotation for a GET action
    //     GET http://localhost:8080/menu-items
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<MenuItem> getAll() {
        // return every menu item (200 OK)
        return menuItemService.getAll();
    }

    // add the annotation for a GET action; the url includes the id
    //     GET http://localhost:8080/menu-items/3
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public MenuItem getById(@PathVariable int id) {
        // return the menu item with this id (200 OK)
        // an unknown id answers 404 Not Found, with a message that names the id
        MenuItem menuItem = menuItemService.getById(id);

        if (menuItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No menu item with id " + id);
        }

        return menuItem;
    }

    // add the annotation for a POST action
    //     POST http://localhost:8080/menu-items     body: a menu item
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<MenuItem> create(@RequestBody MenuItem menuItem) {
        // insert the menu item and return it, with its new id, with status 201 Created
        MenuItem createdItem = menuItemService.create(menuItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }

    // add the annotation for a PUT action; the url includes the id
    //     PUT http://localhost:8080/menu-items/3     body: a menu item
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public MenuItem update(@PathVariable int id, @RequestBody MenuItem menuItem) {
        // replace every field of the menu item and return it (200 OK)
        // an unknown id answers 404 Not Found
        MenuItem updatedItem = menuItemService.update(id, menuItem);

        if (updatedItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No menu item with id " + id);
        }

        return updatedItem;
    }

    // add the annotation for a DELETE action; the url includes the id
    //     DELETE http://localhost:8080/menu-items/3
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        // delete the menu item and answer 204 No Content
        // an unknown id answers 404 Not Found
        if (menuItemService.getById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No menu item with id " + id);
        }
        menuItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
