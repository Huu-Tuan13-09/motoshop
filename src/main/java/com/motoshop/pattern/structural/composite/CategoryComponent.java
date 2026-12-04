package com.motoshop.pattern.structural.composite;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.List;

/**
 * <h3>Design Pattern: Composite (Structural)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Cây danh mục xe máy của MotoShop có nhiều cấp
 * (Tất cả xe → Loại xe [Xe số/Xe ga] → Hãng → Dòng xe). Cần xử lý đồng nhất giữa
 * nút nhánh (nhóm danh mục) và nút lá (dòng xe cụ thể) để dựng menu và đếm tổng số xe đệ quy.</p>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "nodeType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CategoryGroup.class, name = "GROUP"),
        @JsonSubTypes.Type(value = CategoryLeaf.class, name = "LEAF")
})
public interface CategoryComponent {

    Long getId();

    String getName();

    int getProductCount();

    List<CategoryComponent> getChildren();

    boolean isLeaf();

    String render();
}
