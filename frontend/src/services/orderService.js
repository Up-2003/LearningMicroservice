import api from './api';

export const orderService = {
  async createOrder({ userId, shippingAddress, shippingCity, shippingZip, paymentMethod, items }) {
    const response = await api.post('/api/orders', {
      userId,
      shippingAddress,
      shippingCity,
      shippingZip,
      paymentMethod,
      items
    });
    return response.data.data;
  },

  async getOrdersByUserId(userId) {
    const response = await api.get(`/api/orders/user/${userId}`);
    return response.data.data;
  },

  async getOrderById(orderId) {
    const response = await api.get(`/api/orders/${orderId}`);
    return response.data.data;
  }
};
