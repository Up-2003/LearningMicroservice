import React, { useState } from 'react';
import { orderService } from '../services/orderService';

export default function CheckoutModal({
  isOpen,
  onClose,
  cart,
  user,
  onOrderSuccess
}) {
  const [shippingAddress, setShippingAddress] = useState('123 Main Street, Suite 4B');
  const [shippingCity, setShippingCity] = useState('Yangon');
  const [shippingZip, setShippingZip] = useState('11181');
  const [paymentMethod, setPaymentMethod] = useState('CASH_ON_DELIVERY');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [confirmedOrder, setConfirmedOrder] = useState(null);

  if (!isOpen) return null;

  const handlePlaceOrder = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const orderItems = (cart?.items || []).map((item) => ({
        productId: item.productId,
        productName: item.productName,
        price: item.price,
        quantity: item.quantity,
        imageUrl: item.imageUrl
      }));

      const createdOrder = await orderService.createOrder({
        userId: user?.userId || 1,
        shippingAddress,
        shippingCity,
        shippingZip,
        paymentMethod,
        items: orderItems
      });

      setConfirmedOrder(createdOrder);
      onOrderSuccess();
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Order creation failed';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content checkout-modal-content" onClick={(e) => e.stopPropagation()}>
        {confirmedOrder ? (
          <div className="order-confirmed-view">
            <span className="success-icon">🎉</span>
            <h2>Thank you! Your order is placed.</h2>
            <p className="order-number-badge">Order Number: <strong>{confirmedOrder.orderNumber}</strong></p>
            {confirmedOrder.paymentStatus === 'PENDING_CIRCUIT_OPEN' ? (
              <div style={{ backgroundColor: '#fffbe6', border: '1px solid #ffe58f', padding: '10px 14px', borderRadius: '4px', margin: '12px 0', fontSize: '0.88rem', color: '#874d00' }}>
                🛡️ <strong>Circuit Breaker Fallback Notice:</strong><br />
                {confirmedOrder.paymentMessage || 'Online Payment Gateway is currently busy or down. Your order has been placed with Pending Payment status.'}
              </div>
            ) : (
              <p>An email confirmation has been sent to <strong>{user?.email || 'your email'}</strong>.</p>
            )}
            <div className="order-summary-box">
              <p>Total: <strong>${Number(confirmedOrder.totalAmount).toFixed(2)}</strong></p>
              <p>Order Status: <span style={{ fontWeight: 'bold', color: confirmedOrder.status === 'CONFIRMED' ? '#007600' : '#d97706' }}>{confirmedOrder.status}</span></p>
              <p>Shipping to: {confirmedOrder.shippingAddress}, {confirmedOrder.shippingCity}</p>
              <p>Payment Method: {confirmedOrder.paymentMethod} {confirmedOrder.paymentStatus && `(${confirmedOrder.paymentStatus})`}</p>
            </div>
            <button
              className="btn-primary-amazon"
              onClick={() => {
                setConfirmedOrder(null);
                onClose();
              }}
            >
              Continue Shopping
            </button>
          </div>
        ) : (
          <>
            <div className="modal-header">
              <h2>Checkout ({cart?.totalItems || 0} items)</h2>
              <button className="modal-close-btn" onClick={onClose}>✕</button>
            </div>

            {error && <div className="alert-error">⚠️ {error}</div>}

            <form onSubmit={handlePlaceOrder} className="checkout-form">
              <h3>1. Shipping Address</h3>
              <div className="form-group">
                <label>Street Address</label>
                <input
                  type="text"
                  required
                  value={shippingAddress}
                  onChange={(e) => setShippingAddress(e.target.value)}
                />
              </div>

              <div className="form-row">
                <div className="form-group" style={{ flex: 2 }}>
                  <label>City</label>
                  <input
                    type="text"
                    required
                    value={shippingCity}
                    onChange={(e) => setShippingCity(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ flex: 1 }}>
                  <label>ZIP / Postal</label>
                  <input
                    type="text"
                    required
                    value={shippingZip}
                    onChange={(e) => setShippingZip(e.target.value)}
                  />
                </div>
              </div>

              <h3>2. Payment Method</h3>
              <div className="payment-options">
                <label className="payment-radio-label">
                  <input
                    type="radio"
                    name="payment"
                    value="CASH_ON_DELIVERY"
                    checked={paymentMethod === 'CASH_ON_DELIVERY'}
                    onChange={(e) => setPaymentMethod(e.target.value)}
                  />
                  <span>Cash on Delivery (COD)</span>
                </label>

                <label className="payment-radio-label">
                  <input
                    type="radio"
                    name="payment"
                    value="KBZPAY"
                    checked={paymentMethod === 'KBZPAY'}
                    onChange={(e) => setPaymentMethod(e.target.value)}
                  />
                  <span>KBZPay / WavePay Mobile Banking</span>
                </label>

                <label className="payment-radio-label">
                  <input
                    type="radio"
                    name="payment"
                    value="CREDIT_CARD"
                    checked={paymentMethod === 'CREDIT_CARD'}
                    onChange={(e) => setPaymentMethod(e.target.value)}
                  />
                  <span>Credit / Debit Card</span>
                </label>
              </div>

              <h3>3. Order Summary</h3>
              <div className="checkout-order-summary">
                <div className="summary-row">
                  <span>Items ({cart?.totalItems || 0}):</span>
                  <span>${Number(cart?.totalAmount || 0).toFixed(2)}</span>
                </div>
                <div className="summary-row">
                  <span>Shipping & handling:</span>
                  <span style={{ color: '#007600' }}>FREE (Amazon Prime)</span>
                </div>
                <hr />
                <div className="summary-row total-row">
                  <span>Order Total:</span>
                  <span className="total-price">${Number(cart?.totalAmount || 0).toFixed(2)}</span>
                </div>
              </div>

              <button
                type="submit"
                className="btn-primary-amazon place-order-btn"
                disabled={loading || (cart?.items?.length || 0) === 0}
              >
                {loading ? 'Placing Order...' : 'Place your order'}
              </button>
            </form>
          </>
        )}
      </div>
    </div>
  );
}
