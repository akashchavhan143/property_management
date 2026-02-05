import axiosInstance from './axiosInstance';

const API_URL = '/properties';

export const propertyService = {
  createProperty: (data) => {
    return axiosInstance.post(API_URL, data, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  updateProperty: (id, data) => {
    return axiosInstance.put(`${API_URL}/${id}`, data, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  getPropertyById: (id) => {
    return axiosInstance.get(`${API_URL}/${id}`);
  },

  getAllProperties: (params) => {
    return axiosInstance.get(API_URL, { params });
  },

  searchProperties: (filters) => {
    return axiosInstance.get(`${API_URL}/search`, {
      params: filters
    });
  },

  getAgentProperties: (agentId) => {
    return axiosInstance.get(`${API_URL}/agent/${agentId}`);
  },

  deleteProperty: (id) => {
    return axiosInstance.delete(`${API_URL}/${id}`);
  },

  uploadImages: (propertyId, files) => {
    const formData = new FormData();
    files.forEach(file => {
      formData.append('images', file);
    });

    return axiosInstance.post(`${API_URL}/${propertyId}/images`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  uploadVideo: (propertyId, file) => {
    const formData = new FormData();
    formData.append('video', file);

    return axiosInstance.post(`${API_URL}/${propertyId}/video`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  }
};
