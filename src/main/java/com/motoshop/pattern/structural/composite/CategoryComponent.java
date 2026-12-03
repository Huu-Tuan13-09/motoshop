package com.motoshop.pattern.structural.composite;

import java.util.List;

/**
 * <h3>Design Pattern: Composite (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Cây danh mục xe máy của MotoShop có nhiều cấp
 * (Tất cả xe → Loại xe [Xe số/Xe ga] → Hãng → Dòng xe). Cần xử lý đồng nhất giữa
 * nút nhánh (nhóm danh mục) và nút lá (dòng xe cụ thể) để dựng menu và đếm tổng số xe đệ quy.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code CategoryComponent}: Component chung định nghĩa các thao tác
 *   {@link #getName()}, {@link #getProductCount()}, {@link #render()} cho cả nhánh và lá.</li>
 *   <li>{@link CategoryGroup}: Composite đại diện nút nhánh, chứa danh sách {@code CategoryComponent} con
 *   và cộng dồn đệ quy số lượng xe.</li>
 *   <li>{@link CategoryLeaf}: Leaf đại diện nút lá (dòng xe), lưu số lượng xe trực tiếp.</li>
 * </ul>
 */
public interface CategoryComponent {

    Long getId();

    String getName();

    int getProductCount();

    List<CategoryComponent> getChildren();

    boolean isLeaf();

    String render();
}
