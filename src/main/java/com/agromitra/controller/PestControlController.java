package com.agromitra.controller;

import com.agromitra.dto.PestControlDto;
import com.agromitra.service.PestControlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pest-controls")
public class PestControlController {

    private final PestControlService pestControlService;

    public PestControlController(PestControlService pestControlService) {
        this.pestControlService = pestControlService;
    }

    @GetMapping
    public ResponseEntity<List<PestControlDto>> list(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "category", required = false) String category) {
        return ResponseEntity.ok(pestControlService.findAll(query, category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PestControlDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(pestControlService.findById(id));
    }

    @PostMapping
    public ResponseEntity<PestControlDto> create(@Valid @RequestBody PestControlDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pestControlService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PestControlDto> update(@PathVariable Long id,
                                                 @Valid @RequestBody PestControlDto dto) {
        return ResponseEntity.ok(pestControlService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pestControlService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
