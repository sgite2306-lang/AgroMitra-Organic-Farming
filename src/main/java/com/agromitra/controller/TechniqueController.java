package com.agromitra.controller;

import com.agromitra.dto.TechniqueDto;
import com.agromitra.service.TechniqueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/techniques")
public class TechniqueController {

    private final TechniqueService techniqueService;

    public TechniqueController(TechniqueService techniqueService) {
        this.techniqueService = techniqueService;
    }

    @GetMapping
    public ResponseEntity<List<TechniqueDto>> list(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "category", required = false) String category) {
        return ResponseEntity.ok(techniqueService.findAll(query, category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TechniqueDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(techniqueService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TechniqueDto> create(@Valid @RequestBody TechniqueDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(techniqueService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TechniqueDto> update(@PathVariable Long id,
                                               @Valid @RequestBody TechniqueDto dto) {
        return ResponseEntity.ok(techniqueService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        techniqueService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
