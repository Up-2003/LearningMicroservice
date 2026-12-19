import api from './api';

export const notificationService = {
  async getUserNotifications(userId) {
    const response = await api.get(`/api/notifications/user/${userId}`);
    return response.data.data;
  },

  async getUnreadCount(userId) {
    const response = await api.get(`/api/notifications/user/${userId}/unread-count`);
    return response.data.data;
  },

  async markAsRead(notificationId) {
    const response = await api.put(`/api/notifications/${notificationId}/read`);
    return response.data.data;
  },

  async markAllAsRead(userId) {
    const response = await api.put(`/api/notifications/user/${userId}/read-all`);
    return response.data.data;
  }
};
