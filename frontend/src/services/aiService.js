import api from './api';

export const aiService = {
  // Send consultation message with skin type and optional concerns
  consult: async (payload) => {
    // payload: { message, skinType, skinConcerns, makeupPreferences }
    const response = await api.post('/api/ai/chat', payload);
    return response.data;
  },

  // Get curated recommendations and routines for a specific skin type
  getRecommendations: async (skinType) => {
    const params = skinType ? { skinType } : {};
    const response = await api.get('/api/ai/recommendations', { params });
    return response.data;
  },

  // Get information and routines guide for all skin types
  getSkinTypeGuides: async () => {
    const response = await api.get('/api/ai/skin-types');
    return response.data;
  },

  // Health check
  checkHealth: async () => {
    const response = await api.get('/api/ai/health');
    return response.data;
  }
};

export default aiService;
