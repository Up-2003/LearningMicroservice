import api from './api';

export const productService = {
  async getProducts({ categoryId = null, keyword = '', page = 0, size = 12, sortBy = 'id', sortDir = 'desc' } = {}) {
    const params = new URLSearchParams();
    if (categoryId) params.append('categoryId', categoryId);
    if (keyword && keyword.trim()) params.append('keyword', keyword.trim());
    params.append('page', page);
    params.append('size', size);
    params.append('sortBy', sortBy);
    params.append('sortDir', sortDir);

    const response = await api.get(`/api/products?${params.toString()}`);
    return response.data.data;
  },

  async getProductById(id) {
    const response = await api.get(`/api/products/${id}`);
    return response.data.data;
  },

  async getCategories() {
    const response = await api.get('/api/categories');
    return response.data.data;
  }
};
