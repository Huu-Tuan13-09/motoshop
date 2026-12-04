package com.motoshop.controller.api;

import com.motoshop.dto.HomeSummaryDto;
import com.motoshop.service.HomeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/home")
public class HomeApiController {

    private final HomeService homeService;

    public HomeApiController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping
    public ResponseEntity<HomeSummaryDto> home() {
        return ResponseEntity.ok(homeService.getHomeSummary());
    }
}
