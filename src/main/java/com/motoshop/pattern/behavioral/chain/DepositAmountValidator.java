package com.motoshop.pattern.behavioral.chain;

import com.motoshop.exception.OrderValidationException;
import com.motoshop.pattern.creational.singleton.ShopConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Mat xich 4: Kiem tra so tien dat coc / thanh toan du theo ty le tu Singleton {@link ShopConfig}.
 */
public class DepositAmountValidator extends OrderValidationHandler {

    @Override
    protected void doValidate(OrderValidationContext context) {
        BigDecimal total = context.getTotalPrice();
        BigDecimal deposit = context.getDepositAmount();
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderValidationException("Tổng giá trị đơn hàng không hợp lệ.");
        }
        if (deposit == null || deposit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderValidationException("Số tiền thanh toán/đặt cọc phải lớn hơn 0.");
        }
        if (deposit.compareTo(total) > 0) {
            throw new OrderValidationException("Số tiền thanh toán không được vượt quá tổng giá trị đơn hàng.");
        }
        if (context.isPayFull()) {
            if (deposit.compareTo(total) != 0) {
                throw new OrderValidationException("Thanh toán toàn bộ phải bằng đúng tổng giá trị đơn hàng.");
            }
            return;
        }

        BigDecimal minRate = ShopConfig.getInstance().getDepositPercent();
        BigDecimal minDeposit = total.multiply(minRate).setScale(0, RoundingMode.HALF_UP);
        if (deposit.compareTo(minDeposit) < 0) {
            BigDecimal percentDisplay = minRate.multiply(new BigDecimal("100")).stripTrailingZeros();
            throw new OrderValidationException(
                    "Số tiền đặt cọc tối thiểu là " + percentDisplay.toPlainString() + "% tổng giá trị đơn hàng.");
        }
    }
}
