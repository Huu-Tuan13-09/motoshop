package com.motoshop.pattern.structural.decorator;

import java.math.BigDecimal;

/**
 * Mot dong chi tiet trong bang tinh gia lan banh.
 * Gia tri duong la khoan cong them; gia tri am la khoan khuyen mai duoc tru.
 */
public record PriceLine(String label, BigDecimal amount) {
}
