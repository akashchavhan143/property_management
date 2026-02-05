import axiosInstance from './axiosInstance';

const API_URL = '/inquiries';

export const inquiryService = {
  submitInquiry: (propertyId, data) => {
    return axiosInstance.post(`${API_URL}/submit/${propertyId}`, data);
  },

  getInquiry: (id) => {
    return axiosInstance.get(`${API_URL}/${id}`);
  },

  getAgentInquiries: (params) => {
    return axiosInstance.get(`${API_URL}/agent/leads`, { params });
  },

  getBuyerInquiries: () => {
    return axiosInstance.get(`${API_URL}/buyer/inquiries`);
  },

  updateInquiryStatus: (id, status) => {
    return axiosInstance.put(`${API_URL}/${id}/status`, null, {
      params: { status }
    });
  },

  markAsContacted: (id) => {
    return axiosInstance.put(`${API_URL}/${id}/contact`);
  },

  deleteInquiry: (id) => {
    return axiosInstance.delete(`${API_URL}/${id}`);
  },

  getNewLeadsCount: () => {
    return axiosInstance.get(`${API_URL}/agent/leads-count`);
  }
};
