package com.motoshop.controller.web;

import com.motoshop.service.CompareService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller so sanh toi da 3 mau xe.
 */
@Controller
@RequestMapping("/compare")
public class CompareController {

    private static final String SESSION_KEY = "compareVehicleIds";

    private final CompareService compareService;

    public CompareController(CompareService compareService) {
        this.compareService = compareService;
    }

    @GetMapping
    public String viewCompare(HttpSession session, Model model) {
        List<Long> ids = getCompareIds(session);
        model.addAttribute("vehicles", compareService.getComparisonList(ids));
        model.addAttribute("maxCount", CompareService.MAX_COMPARE_COUNT);
        return "web/compare";
    }

    @PostMapping("/add/{id}")
    public String addVehicle(@PathVariable Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            List<Long> updated = compareService.addVehicle(getCompareIds(session), id);
            session.setAttribute(SESSION_KEY, updated);
            redirectAttributes.addFlashAttribute("compareMessage", "Đã thêm xe vào danh sách so sánh.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("compareError", ex.getMessage());
        }
        return "redirect:/compare";
    }

    @PostMapping("/remove/{id}")
    public String removeVehicle(@PathVariable Long id, HttpSession session) {
        List<Long> updated = compareService.removeVehicle(getCompareIds(session), id);
        session.setAttribute(SESSION_KEY, updated);
        return "redirect:/compare";
    }

    @PostMapping("/clear")
    public String clearComparison(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
        return "redirect:/compare";
    }

    @SuppressWarnings("unchecked")
    private List<Long> getCompareIds(HttpSession session) {
        Object attr = session.getAttribute(SESSION_KEY);
        if (attr instanceof List<?> list) {
            return (List<Long>) list;
        }
        return List.of();
    }
}
