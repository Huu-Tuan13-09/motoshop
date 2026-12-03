package com.motoshop.pattern.structural.bridge;

import com.motoshop.model.entity.User;

/**
 * RefinedAbstraction: Thong bao canh bao ton kho thap gui cho Admin.
 */
public class LowStockAlertNotification extends Notification {

    private final String vehicleName;
    private final String colorName;
    private final String sku;
    private final int remainingQty;

    public LowStockAlertNotification(MessageChannel channel,
                                     String vehicleName,
                                     String colorName,
                                     String sku,
                                     int remainingQty) {
        super(channel);
        this.vehicleName = vehicleName;
        this.colorName = colorName;
        this.sku = sku;
        this.remainingQty = remainingQty;
    }

    @Override
    public void sendTo(User recipient) {
        String title = "Cảnh báo tồn kho thấp: " + vehicleName;
        String content = "Mẫu xe " + vehicleName + " (màu " + colorName + ", SKU: " + sku
                + ") chỉ còn " + remainingQty + " xe trong kho. Vui lòng nhập thêm hàng.";
        channel.send(recipient, title, content);
    }
}
