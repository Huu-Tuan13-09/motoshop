package com.motoshop.controller.web;

import com.motoshop.dto.QuoteForm;
import com.motoshop.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller trang tinh gia lan banh (Decorator) va tra gop (Strategy).
 */
@Controller
@RequestMapping("/quote")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @GetMapping
    public String showQuotePage(@RequestParam(required = false) Long vehicleId,
                                @RequestParam(required = false) Long variantId,
                                Model model) {
        QuoteForm form = quoteService.createDefaultForm(vehicleId, variantId);
        model.addAttribute("quoteForm", form);
        model.addAttribute("options", quoteService.getQuoteOptions(form.getVehicleId()));
        if (form.getVehicleId() != null) {
            model.addAttribute("quoteResult", quoteService.calculateQuote(form));
        }
        return "web/quote";
    }

    @PostMapping
    public String calculateQuote(@Valid @ModelAttribute("quoteForm") QuoteForm quoteForm,
                                 BindingResult bindingResult,
                                 Model model) {
        model.addAttribute("options", quoteService.getQuoteOptions(quoteForm.getVehicleId()));
        if (bindingResult.hasErrors()) {
            return "web/quote";
        }
        model.addAttribute("quoteResult", quoteService.calculateQuote(quoteForm));
        return "web/quote";
    }
}
