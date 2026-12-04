package com.motoshop.controller.api;

import com.motoshop.dto.QuoteForm;
import com.motoshop.dto.QuoteOptionsDto;
import com.motoshop.dto.QuoteResultDto;
import com.motoshop.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * RESTful API tinh gia lan banh (Decorator) va lich tra gop (Strategy).
 */
@RestController
@RequestMapping("/api/v1/quote")
public class QuoteApiController {

    private final QuoteService quoteService;

    public QuoteApiController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @GetMapping
    public ResponseEntity<QuoteInitResponse> getOptions(@RequestParam(required = false) Long vehicleId,
                                                        @RequestParam(required = false) Long variantId) {
        QuoteForm form = quoteService.createDefaultForm(vehicleId, variantId);
        QuoteOptionsDto options = quoteService.getQuoteOptions(form.getVehicleId());
        QuoteResultDto result = form.getVehicleId() != null ? quoteService.calculateQuote(form) : null;
        return ResponseEntity.ok(new QuoteInitResponse(form, options, result));
    }

    @PostMapping
    public ResponseEntity<QuoteResultDto> calculate(@Valid @RequestBody QuoteForm quoteForm) {
        return ResponseEntity.ok(quoteService.calculateQuote(quoteForm));
    }

    public record QuoteInitResponse(
            QuoteForm form,
            QuoteOptionsDto options,
            QuoteResultDto result
    ) {
    }
}
