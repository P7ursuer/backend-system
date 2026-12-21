package com.backend.backend_system.controller;

import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.ParkingSpace;
import com.backend.backend_system.service.NavigationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nav")
@RequiredArgsConstructor
public class NavigationController {

    private final NavigationService navigationService;

    @GetMapping("/available/{lotId}")
    @PreAuthorize("hasAuthority('nav:available')")
    public Result<Map<String, Object>> available(@PathVariable Long lotId) {
        return Result.ok(navigationService.available(lotId));
    }

    @GetMapping("/available/all")
    @PreAuthorize("hasAuthority('nav:available')")
    public Result<List<Map<String, Object>>> allAvailable() {
        return Result.ok(navigationService.allLotsAvailable());
    }

    @GetMapping("/findCar")
    @PreAuthorize("hasAuthority('nav:findCar')")
    public Result<Map<String, Object>> findCar(@RequestParam String plateNo) {
        return Result.ok(navigationService.reverseFind(plateNo));
    }

    @GetMapping("/recommend")
    @PreAuthorize("hasAuthority('nav:recommend')")
    public Result<List<ParkingSpace>> recommend(@RequestParam Long lotId,
                                                @RequestParam(required = false) String spaceType) {
        return Result.ok(navigationService.recommend(lotId, spaceType));
    }
}
