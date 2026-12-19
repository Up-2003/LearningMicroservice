import api from './api';

export const cartService = {
  async getCart(userId) {
    const response = await api.get(`/api/cart/${userId}`);
    return response.data.data;
  },

  async addToCart({ userId, productId, productName, price, quantity = 1, imageUrl = '' }) {
    const response = await api.post('/api/cart/items', {
      userId,
      productId,
      productName,
      price,
      quantity,
      imageUrl
    });
    return response.data.data;
  },

  async updateItemQuantity(userId, itemId, quantity) {
    const response = await api.put(`/api/cart/${userId}/items/${itemId}`, { quantity });
    return response.data.data;
  },

  async removeItem(userId, itemId) {
    const response = await api.delete(`/api/cart/${userId}/items/${itemId}`);
    return response.data.data;
  },

  async clearCart(userId) {
    const response = await api.delete(`/api/cart/${userId}`);
    return response.data;
  }
};
