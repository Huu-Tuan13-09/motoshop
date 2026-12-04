import React from 'react';
import { CategoryNode } from '../types';

interface Props {
  node: CategoryNode;
  selectedId: number | null;
  onSelect: (categoryId: number | null) => void;
}

export const CategoryTree: React.FC<Props> = ({ node, selectedId, onSelect }) => {
  const isActive = (node.id === null && selectedId === null) || (node.id !== null && node.id === selectedId);
  return (
    <ul className="list-unstyled ms-2 mb-1">
      <li>
        <button
          type="button"
          onClick={() => onSelect(node.id)}
          className={`btn btn-link btn-sm w-100 d-flex justify-content-between align-items-center text-decoration-none py-1 px-1 text-start ${
            isActive ? 'fw-bold text-primary' : 'text-dark'
          }`}
        >
          <span>{node.name}</span>
          <span className="badge bg-light text-secondary border">{node.productCount}</span>
        </button>
        {node.children?.map((child, idx) => (
          <CategoryTree
            key={child.id ?? `${node.name}-${idx}`}
            node={child}
            selectedId={selectedId}
            onSelect={onSelect}
          />
        ))}
      </li>
    </ul>
  );
};
