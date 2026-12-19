import api from './api';

export const authService = {
  async login(usernameOrEmail, password) {
    const response = await api.post('/api/auth/login', { usernameOrEmail, password });
    if (response.data.success) {
      const authData = response.data.data;
      localStorage.setItem('token', authData.token);
      localStorage.setItem('user', JSON.stringify(authData));
      return authData;
    }
    throw new Error(response.data.message || 'Login failed');
  },

  async register(username, email, password, fullName) {
    const response = await api.post('/api/auth/register', {
      username,
      email,
      password,
      fullName
    });
    if (response.data.success) {
      const authData = response.data.data;
      localStorage.setItem('token', authData.token);
      localStorage.setItem('user', JSON.stringify(authData));
      return authData;
    }
    throw new Error(response.data.message || 'Registration failed');
  },

  getCurrentUser() {
    const userStr = localStorage.getItem('user');
    return userStr ? JSON.parse(userStr) : null;
  },

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  }
};
