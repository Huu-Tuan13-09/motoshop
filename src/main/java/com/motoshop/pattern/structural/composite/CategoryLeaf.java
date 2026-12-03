package com.motoshop.pattern.structural.composite;

import java.util.Collections;
import java.util.List;

/**
 * Nut la (Leaf) trong cay danh muc Composite, dai dien cho mot dong xe cu the.
 */
public class CategoryLeaf implements CategoryComponent {

    private final Long id;
    private final String name;
    private final int productCount;

    public CategoryLeaf(Long id, String name, int productCount) {
        this.id = id;
        this.name = name;
        this.productCount = Math.max(0, productCount);
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getProductCount() {
        return productCount;
    }

    @Override
    public List<CategoryComponent> getChildren() {
        return Collections.emptyList();
    }

    @Override
    public boolean isLeaf() {
        return true;
    }

    @Override
    public String render() {
        return name + " (" + productCount + ")";
    }
}
