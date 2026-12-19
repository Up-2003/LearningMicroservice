import React, { useEffect, useState } from 'react';
import { orderService } from '../services/orderService';

export default function OrdersModal({ isOpen, onClose, user }) {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (isOpen && user?.userId) {
      loadOrders();
    }
  }, [isOpen, user]);

  const loadOrders = async () => {
    setLoading(true);
    try {
      const data = await orderService.getOrdersByUserId(user.userId);
      setOrders(data || []);
    } catch (err) {
      console.error('Failed to load orders', err);
    } finally {
      setLoading(false);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content orders-modal-content" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Your Orders</h2>
          <button className="modal-close-btn" onClick={onClose}>✕</button>
        </div>

        <div className="orders-body">
          {loading ? (
            <div className="loading-state">Loading your order history...</div>
          ) : !user ? (
            <div className="empty-state">Please sign in to view your order history.</div>
          ) : orders.length === 0 ? (
            <div className="empty-state">
              <span style={{ fontSize: '2.5rem' }}>📦</span>
              <h3>No orders found</h3>
              <p>Looks like you haven't placed an order yet.</p>
            </div>
          ) : (
            <div className="orders-list">
              {orders.map((order) => (
                <div key={order.id} className="order-card">
                  <div className="order-card-header">
                    <div className="order-meta">
                      <span className="order-meta-label">ORDER PLACED</span>
                      <span className="order-meta-val">
                        {new Date(order.createdAt).toLocaleDateString()}
                      </span>
                    </div>

                    <div className="order-meta">
                      <span className="order-meta-label">TOTAL</span>
                      <span className="order-meta-val">${Number(order.totalAmount).toFixed(2)}</span>
                    </div>

                    <div className="order-meta">
                      <span className="order-meta-label">SHIP TO</span>
                      <span className="order-meta-val">{order.shippingAddress}</span>
                    </div>

                    <div className="order-meta order-number-meta">
                      <span className="order-meta-label">ORDER # {order.orderNumber}</span>
                      <span className={`status-pill status-${order.status.toLowerCase()}`}>
                        {order.status}
                      </span>
                    </div>
                  </div>

                  <div className="order-card-items">
                    {(order.items || []).map((item) => (
                      <div key={item.id} className="order-item-row">
                        <img
                          src={item.imageUrl || 'https://via.placeholder.com/80'}
                          alt={item.productName}
                          className="order-item-img"
                        />
                        <div className="order-item-details">
                          <h4>{item.productName}</h4>
                          <p>Quantity: {item.quantity}</p>
                          <p className="order-item-price">
                            ${Number(item.price).toFixed(2)} (${Number(item.subtotal).toFixed(2)} total)
                          </p>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
