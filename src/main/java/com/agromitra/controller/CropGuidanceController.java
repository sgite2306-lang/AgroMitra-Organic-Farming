package com.agromitra.controller;

import com.agromitra.dto.CropGuidanceDto;
import com.agromitra.service.CropGuidanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crops")
public class CropGuidanceController {

    private final CropGuidanceService cropGuidanceService;

    public CropGuidanceController(CropGuidanceService cropGuidanceService) {
        this.cropGuidanceService = cropGuidanceService;
    }

    @GetMapping
    public ResponseEntity<List<CropGuidanceDto>> list(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "cropType", required = false) String cropType,
            @RequestParam(name = "season", required = false) String season) {
        return ResponseEntity.ok(cropGuidanceService.findAll(query, cropType, season));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CropGuidanceDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(cropGuidanceService.findById(id));
    }

    @PostMapping
    public ResponseEntity<CropGuidanceDto> create(@Valid @RequestBody CropGuidanceDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cropGuidanceService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CropGuidanceDto> update(@PathVariable Long id,
                                                  @Valid @RequestBody CropGuidanceDto dto) {
        return ResponseEntity.ok(cropGuidanceService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cropGuidanceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
