import React, { useState } from 'react';

export default function ProductCard({ product, onAddToCart }) {
  const [adding, setAdding] = useState(false);
  const [added, setAdded] = useState(false);

  const handleAdd = async () => {
    if (adding) return;
    setAdding(true);
    try {
      await onAddToCart(product);
      setAdded(true);
      setTimeout(() => setAdded(false), 1500);
    } finally {
      setAdding(false);
    }
  };

  const isOutOfStock = product.stockQuantity <= 0;

  return (
    <div className="product-card">
      {/* Category Tag */}
      {product.categoryName && (
        <span className="product-category-tag">{product.categoryName}</span>
      )}

      {/* Image */}
      <div className="product-image-container">
        <img
          src={product.imageUrl || 'https://via.placeholder.com/300x200?text=No+Image'}
          alt={product.name}
          className="product-image"
          onError={(e) => {
            e.target.onerror = null;
            e.target.src = 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400';
          }}
        />
      </div>

      {/* Details */}
      <div className="product-details">
        <h3 className="product-title" title={product.name}>
          {product.name}
        </h3>

        {/* Rating Mockup */}
        <div className="product-rating">
          <span className="stars">★★★★☆</span>
          <span className="rating-count">({Math.floor(Math.random() * 200) + 25})</span>
        </div>

        <p className="product-description" title={product.description}>
          {product.description}
        </p>

        {/* Price & Stock */}
        <div className="product-price-row">
          <div className="product-price">
            <span className="price-symbol">$</span>
            <span className="price-integer">{Math.floor(product.price)}</span>
            <span className="price-fraction">
              {((product.price % 1) * 100).toFixed(0).padStart(2, '0')}
            </span>
          </div>

          <span className={`stock-status ${isOutOfStock ? 'out-of-stock' : 'in-stock'}`}>
            {isOutOfStock ? 'Out of Stock' : `${product.stockQuantity} in stock`}
          </span>
        </div>

        {/* Action Button */}
        <button
          className={`btn-add-to-cart ${added ? 'btn-added' : ''}`}
          disabled={isOutOfStock || adding}
          onClick={handleAdd}
        >
          {added ? '✓ Added to Cart' : adding ? 'Adding...' : 'Add to Cart'}
        </button>
      </div>
    </div>
  );
}
