package com.motoshop.controller.api;

import com.motoshop.dto.VehicleDetailDto;
import com.motoshop.service.CompareService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * RESTful API so sanh toi da 3 mau xe luu qua Spring Session.
 */
@RestController
@RequestMapping("/api/v1/compare")
public class CompareApiController {

    private static final String SESSION_KEY = "compareVehicleIds";

    private final CompareService compareService;

    public CompareApiController(CompareService compareService) {
        this.compareService = compareService;
    }

    @GetMapping
    public ResponseEntity<CompareResponse> viewCompare(HttpServletRequest request) {
        List<Long> ids = getCompareIds(request.getSession(false));
        return ResponseEntity.ok(new CompareResponse(
                compareService.getComparisonList(ids),
                CompareService.MAX_COMPARE_COUNT
        ));
    }

    @PostMapping("/{id}")
    public ResponseEntity<CompareResponse> addVehicle(@PathVariable Long id, HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        List<Long> updated = compareService.addVehicle(getCompareIds(session), id);
        session.setAttribute(SESSION_KEY, updated);
        return ResponseEntity.ok(new CompareResponse(
                compareService.getComparisonList(updated),
                CompareService.MAX_COMPARE_COUNT
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CompareResponse> removeVehicle(@PathVariable Long id, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        List<Long> updated = compareService.removeVehicle(getCompareIds(session), id);
        if (session != null) {
            session.setAttribute(SESSION_KEY, updated);
        }
        return ResponseEntity.ok(new CompareResponse(
                compareService.getComparisonList(updated),
                CompareService.MAX_COMPARE_COUNT
        ));
    }

    @DeleteMapping
    public ResponseEntity<CompareResponse> clearComparison(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SESSION_KEY);
        }
        return ResponseEntity.ok(new CompareResponse(List.of(), CompareService.MAX_COMPARE_COUNT));
    }

    @SuppressWarnings("unchecked")
    private List<Long> getCompareIds(HttpSession session) {
        if (session == null) {
            return List.of();
        }
        Object attr = session.getAttribute(SESSION_KEY);
        if (attr instanceof List<?> list) {
            return (List<Long>) list;
        }
        return List.of();
    }

    public record CompareResponse(List<VehicleDetailDto> vehicles, int maxCount) {
    }
}
