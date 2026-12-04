package com.motoshop.pattern.structural.composite;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Nut nhanh (Composite) trong cay danh muc, chua danh sach nut con va dem so xe de quy.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CategoryGroup implements CategoryComponent {

    private final Long id;
    private final String name;
    private final int directProductCount;
    private final List<CategoryComponent> children = new ArrayList<>();

    public CategoryGroup(Long id, String name) {
        this(id, name, 0, List.of());
    }

    public CategoryGroup(Long id, String name, int directProductCount) {
        this(id, name, directProductCount, List.of());
    }

    @JsonCreator
    public CategoryGroup(@JsonProperty("id") Long id,
                         @JsonProperty("name") String name,
                         @JsonProperty("directProductCount") int directProductCount,
                         @JsonProperty("children") List<CategoryComponent> children) {
        this.id = id;
        this.name = name;
        this.directProductCount = Math.max(0, directProductCount);
        if (children != null) {
            for (CategoryComponent child : children) {
                add(child);
            }
        }
    }

    public int getDirectProductCount() {
        return directProductCount;
    }

    public void add(CategoryComponent component) {
        if (component != null) {
            children.add(component);
        }
    }

    public void remove(CategoryComponent component) {
        children.remove(component);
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
        int total = directProductCount;
        for (CategoryComponent child : children) {
            total += child.getProductCount();
        }
        return total;
    }

    @Override
    public List<CategoryComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public boolean isLeaf() {
        return false;
    }

    @Override
    public String render() {
        StringBuilder sb = new StringBuilder();
        renderRecursive(this, 0, sb);
        return sb.toString();
    }

    private void renderRecursive(CategoryComponent node, int depth, StringBuilder sb) {
        sb.append("  ".repeat(depth))
          .append("- ")
          .append(node.getName())
          .append(" (")
          .append(node.getProductCount())
          .append(")\n");
        for (CategoryComponent child : node.getChildren()) {
            if (child.isLeaf()) {
                sb.append("  ".repeat(depth + 1))
                  .append("- ")
                  .append(child.render())
                  .append("\n");
            } else {
                renderRecursive(child, depth + 1, sb);
            }
        }
    }
}
