package com.example.hotel.controller.admin;

import com.example.hotel.service.DatabaseSeederService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/seeder")
@RequiredArgsConstructor
public class DatabaseSeederController {

    private final DatabaseSeederService databaseSeederService;

    @PostMapping("/run")
    // @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> runSeeder() {
        databaseSeederService.seedDatabase();
        return ResponseEntity.ok("Database seeding completed successfully. 1000+ records generated per table.");
    }
}
