import axiosInstance from './axiosInstance';

const API_URL = '/auth';

export const authService = {
  signup: (data) => {
    return axiosInstance.post(`${API_URL}/signup`, data);
  },

  login: (data) => {
    return axiosInstance.post(`${API_URL}/login`, data);
  },

  logout: () => {
    return axiosInstance.post(`${API_URL}/logout`);
  },

  refreshToken: (email) => {
    return axiosInstance.post(`${API_URL}/refresh`, null, {
      params: { email }
    });
  },

  getCurrentUser: () => {
    return axiosInstance.get(`${API_URL}/me`);
  }
};
