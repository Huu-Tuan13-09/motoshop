package com.motoshop.service;

import com.motoshop.dto.QuoteForm;
import com.motoshop.dto.QuoteOptionsDto;
import com.motoshop.dto.QuoteResultDto;

/**
 * Nghiep vu tinh gia lan banh (Decorator) va ke hoach tra gop (Strategy).
 */
public interface QuoteService {

    QuoteForm createDefaultForm(Long vehicleId, Long variantId);

    QuoteOptionsDto getQuoteOptions(Long selectedVehicleId);

    QuoteResultDto calculateQuote(QuoteForm form);
}
