package com.agromitra.controller;

import com.agromitra.dto.SearchResultDto;
import com.agromitra.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public ResponseEntity<SearchResultDto> search(
            @RequestParam(name = "q", defaultValue = "") String query,
            @RequestParam(name = "type", defaultValue = "all") String type) {
        return ResponseEntity.ok(searchService.search(query, type));
    }
}
