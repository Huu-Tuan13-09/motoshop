package com.motoshop.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller trang chu (Giai doan 0 - khung khoi tao).
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "MotoShop - Cửa hàng xe máy");
        return "web/home";
    }
}
