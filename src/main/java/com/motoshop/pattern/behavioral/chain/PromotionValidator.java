package com.motoshop.pattern.behavioral.chain;

import com.motoshop.exception.OrderValidationException;
import com.motoshop.model.entity.Promotion;
import java.time.LocalDate;

/**
 * Mat xich 3: Kiem tra tinh hop le va luot su dung con lai cua ma khuyen mai.
 */
public class PromotionValidator extends OrderValidationHandler {

    @Override
    protected void doValidate(OrderValidationContext context) {
        String code = context.getPromotionCode();
        if (code == null || code.isBlank()) {
            return;
        }
        Promotion promotion = context.getPromotion();
        if (promotion == null || !promotion.isActive()) {
            throw new OrderValidationException("Mã khuyến mãi '" + code.trim() + "' không tồn tại hoặc đã ngưng áp dụng.");
        }
        LocalDate ref = context.getReferenceDate();
        if ((promotion.getValidFrom() != null && ref.isBefore(promotion.getValidFrom()))
                || (promotion.getValidTo() != null && ref.isAfter(promotion.getValidTo()))) {
            throw new OrderValidationException("Mã khuyến mãi '" + code.trim() + "' đã hết hạn hoặc chưa tới thời gian áp dụng.");
        }
        if (promotion.getMaxUses() != null && promotion.getUsedCount() >= promotion.getMaxUses()) {
            throw new OrderValidationException("Mã khuyến mãi '" + code.trim() + "' đã hết lượt sử dụng.");
        }
    }
}
