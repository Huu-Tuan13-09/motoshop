package com.motoshop.pattern.structural.composite;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.List;

/**
 * Nut la (Leaf) trong cay danh muc Composite, dai dien cho mot dong xe cu the.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CategoryLeaf implements CategoryComponent {

    private final Long id;
    private final String name;
    private final int productCount;

    @JsonCreator
    public CategoryLeaf(@JsonProperty("id") Long id,
                        @JsonProperty("name") String name,
                        @JsonProperty("productCount") int productCount) {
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
