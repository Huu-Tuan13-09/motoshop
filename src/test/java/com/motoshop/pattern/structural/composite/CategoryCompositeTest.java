package com.motoshop.pattern.structural.composite;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Composite ({@link CategoryComponent}, {@link CategoryGroup}, {@link CategoryLeaf}).
 */
class CategoryCompositeTest {

    @Test
    void parentCountEqualsRecursiveSumOfChildren() {
        CategoryGroup root = new CategoryGroup(null, "Tất cả xe");

        CategoryGroup xeSo = new CategoryGroup(1L, "Xe số");
        CategoryGroup hondaXeSo = new CategoryGroup(3L, "Honda (Xe số)");
        hondaXeSo.add(new CategoryLeaf(11L, "Xe số phổ thông Honda", 2));
        hondaXeSo.add(new CategoryLeaf(12L, "Xe côn tay Honda", 1));

        CategoryGroup yamahaXeSo = new CategoryGroup(4L, "Yamaha (Xe số)");
        yamahaXeSo.add(new CategoryLeaf(13L, "Xe số phổ thông Yamaha", 1));
        yamahaXeSo.add(new CategoryLeaf(14L, "Xe côn tay Yamaha", 1));

        xeSo.add(hondaXeSo);
        xeSo.add(yamahaXeSo);

        CategoryGroup xeGa = new CategoryGroup(2L, "Xe ga");
        CategoryGroup hondaXeGa = new CategoryGroup(7L, "Honda (Xe ga)");
        hondaXeGa.add(new CategoryLeaf(17L, "Xe ga đô thị Honda", 2));
        hondaXeGa.add(new CategoryLeaf(18L, "Xe ga cao cấp Honda", 1));
        xeGa.add(hondaXeGa);

        root.add(xeSo);
        root.add(xeGa);

        assertEquals(3, hondaXeSo.getProductCount());
        assertEquals(2, yamahaXeSo.getProductCount());
        assertEquals(5, xeSo.getProductCount());
        assertEquals(3, xeGa.getProductCount());
        assertEquals(8, root.getProductCount());
        assertFalse(root.isLeaf());
        assertTrue(hondaXeSo.getChildren().get(0).isLeaf());
    }

    @Test
    void renderOutputsHierarchicalTreeWithCounts() {
        CategoryGroup root = new CategoryGroup(null, "Tất cả xe");
        CategoryGroup xeGa = new CategoryGroup(2L, "Xe ga");
        xeGa.add(new CategoryLeaf(17L, "Xe ga đô thị Honda", 2));
        root.add(xeGa);

        String rendered = root.render();

        assertTrue(rendered.contains("Tất cả xe (2)"));
        assertTrue(rendered.contains("Xe ga (2)"));
        assertTrue(rendered.contains("Xe ga đô thị Honda (2)"));
    }
}
