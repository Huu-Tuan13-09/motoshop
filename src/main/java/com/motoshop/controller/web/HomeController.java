package com.motoshop.controller.web;

import com.motoshop.service.HomeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller trang chu MotoShop.
 */
@Controller
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "MotoShop - Cửa hàng xe máy mới");
        model.addAttribute("summary", homeService.getHomeSummary());
        return "web/home";
    }
}
