import React from 'react';

export default function CartDrawer({
  isOpen,
  onClose,
  cart,
  onUpdateQuantity,
  onRemoveItem,
  onClearCart,
  onProceedToCheckout
}) {
  if (!isOpen) return null;

  const items = cart?.items || [];
  const totalAmount = cart?.totalAmount || 0;
  const totalItems = cart?.totalItems || 0;

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="cart-drawer-content" onClick={(e) => e.stopPropagation()}>
        {/* Header */}
        <div className="modal-header">
          <h2>Shopping Cart ({totalItems} items)</h2>
          <button className="modal-close-btn" onClick={onClose}>✕</button>
        </div>

        {/* Items List */}
        <div className="cart-items-body">
          {items.length === 0 ? (
            <div className="empty-cart-view">
              <span className="empty-cart-icon">🛒</span>
              <h3>Your Amazon Cart is empty</h3>
              <p>Explore our catalog to find great deals.</p>
              <button className="btn-primary" onClick={onClose}>
                Continue Shopping
              </button>
            </div>
          ) : (
            <>
              <div className="cart-items-list">
                {items.map((item) => (
                  <div key={item.id} className="cart-item-row">
                    <img
                      src={item.imageUrl || 'https://via.placeholder.com/100'}
                      alt={item.productName}
                      className="cart-item-img"
                    />

                    <div className="cart-item-info">
                      <h4 className="cart-item-title">{item.productName}</h4>
                      <p className="cart-item-price">${Number(item.price).toFixed(2)} each</p>

                      {/* Quantity Controls */}
                      <div className="cart-qty-controls">
                        <button
                          className="qty-btn"
                          disabled={item.quantity <= 1}
                          onClick={() => onUpdateQuantity(item.id, item.quantity - 1)}
                        >
                          -
                        </button>
                        <span className="qty-val">{item.quantity}</span>
                        <button
                          className="qty-btn"
                          onClick={() => onUpdateQuantity(item.id, item.quantity + 1)}
                        >
                          +
                        </button>

                        <button
                          className="delete-item-btn"
                          onClick={() => onRemoveItem(item.id)}
                        >
                          Delete
                        </button>
                      </div>
                    </div>

                    <div className="cart-item-subtotal">
                      ${Number(item.subtotal).toFixed(2)}
                    </div>
                  </div>
                ))}
              </div>

              {/* Summary and Checkout */}
              <div className="cart-footer">
                <div className="cart-subtotal-row">
                  <span>Subtotal ({totalItems} items):</span>
                  <span className="subtotal-amount">${Number(totalAmount).toFixed(2)}</span>
                </div>

                <div className="cart-actions-row">
                  <button className="btn-secondary" onClick={onClearCart}>
                    Clear Cart
                  </button>
                  <button
                    className="btn-primary-amazon checkout-btn"
                    onClick={onProceedToCheckout}
                  >
                    Proceed to Checkout
                  </button>
                </div>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
