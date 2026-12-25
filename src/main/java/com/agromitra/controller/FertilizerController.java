package com.agromitra.controller;

import com.agromitra.dto.FertilizerDto;
import com.agromitra.service.FertilizerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fertilizers")
public class FertilizerController {

    private final FertilizerService fertilizerService;

    public FertilizerController(FertilizerService fertilizerService) {
        this.fertilizerService = fertilizerService;
    }

    @GetMapping
    public ResponseEntity<List<FertilizerDto>> list(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "category", required = false) String category) {
        return ResponseEntity.ok(fertilizerService.findAll(query, category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FertilizerDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(fertilizerService.findById(id));
    }

    @PostMapping
    public ResponseEntity<FertilizerDto> create(@Valid @RequestBody FertilizerDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fertilizerService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FertilizerDto> update(@PathVariable Long id,
                                                @Valid @RequestBody FertilizerDto dto) {
        return ResponseEntity.ok(fertilizerService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        fertilizerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
