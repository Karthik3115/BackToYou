import axiosClient from './axiosClient';

export const authApi = {
  register: (payload) => axiosClient.post('/auth/register', payload),
  login: (payload) => axiosClient.post('/auth/login', payload),
  forgotPassword: (payload) => axiosClient.post('/auth/forgot-password', payload),
  resetPassword: (payload) => axiosClient.post('/auth/reset-password', payload),
  getProfile: () => axiosClient.get('/auth/me'),
  updateProfile: (payload) => axiosClient.put('/auth/profile', payload),
  changePassword: (payload) => axiosClient.put('/auth/change-password', payload),
};

export const itemApi = {
  getAll: (params) => axiosClient.get('/items', { params }),
  search: (params) => axiosClient.get('/items/search', { params }),
  getById: (id) => axiosClient.get(`/items/${id}`),
  getByReferenceId: (refId) => axiosClient.get(`/items/reference/${encodeURIComponent(refId)}`),
  getMyReports: (params) => axiosClient.get('/items/my-reports', { params }),
  reportLost: (itemPayload, imageFile) => {
    const formData = new FormData();
    formData.append('item', new Blob([JSON.stringify(itemPayload)], { type: 'application/json' }));
    if (imageFile) formData.append('image', imageFile);
    return axiosClient.post('/items/lost', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  reportFound: (itemPayload, imageFile) => {
    const formData = new FormData();
    formData.append('item', new Blob([JSON.stringify(itemPayload)], { type: 'application/json' }));
    if (imageFile) formData.append('image', imageFile);
    return axiosClient.post('/items/found', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  updateItem: (id, itemPayload, imageFile) => {
    const formData = new FormData();
    formData.append('item', new Blob([JSON.stringify(itemPayload)], { type: 'application/json' }));
    if (imageFile) formData.append('image', imageFile);
    return axiosClient.put(`/items/${id}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  deleteItem: (id) => axiosClient.delete(`/items/${id}`),
};

export const fileApi = {
  upload: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return axiosClient.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

export const claimApi = {
  submitClaim: (claimPayload, documentFile) => {
    const formData = new FormData();
    formData.append('claim', new Blob([JSON.stringify(claimPayload)], { type: 'application/json' }));
    if (documentFile) formData.append('document', documentFile);
    return axiosClient.post('/claims', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  getMyClaims: (params) => axiosClient.get('/claims/my-claims', { params }),
};

export const recoveryApi = {
  getMyRecoveries: (params) => axiosClient.get('/recovery/my-recoveries', { params }),
  confirmCollection: (itemId, payload) => axiosClient.post(`/recovery/${itemId}/confirm`, payload || {}),
};

export const notificationApi = {
  getAll: (params) => axiosClient.get('/notifications', { params }),
  markAsRead: (id) => axiosClient.put(`/notifications/${id}/read`),
  markAllAsRead: () => axiosClient.put('/notifications/read-all'),
};

export const dashboardApi = {
  getUserDashboard: () => axiosClient.get('/dashboard/user'),
};

export const moderatorApi = {
  getQueue: (params) => axiosClient.get('/moderator/items', { params }),
  verifyItem: (id, notes) => axiosClient.put(`/moderator/items/${id}/verify`, { notes }),
  flagItem: (id, notes) => axiosClient.put(`/moderator/items/${id}/flag`, { notes }),
  removeItem: (id, notes) => axiosClient.put(`/moderator/items/${id}/remove`, { notes }),
  removeImage: (id) => axiosClient.delete(`/moderator/items/${id}/image`),
  getClaims: (params) => axiosClient.get('/moderator/claims', { params }),
  forwardClaim: (id, remarks) => axiosClient.put(`/moderator/claims/${id}/forward`, { remarks }),
};

export const adminApi = {
  getDashboard: () => axiosClient.get('/admin/dashboard'),
  getUsers: (params) => axiosClient.get('/admin/users', { params }),
  updateUserRole: (id, role) => axiosClient.put(`/admin/users/${id}/role`, { role }),
  toggleUserActive: (id) => axiosClient.put(`/admin/users/${id}/toggle-active`),
  getItems: (params) => axiosClient.get('/admin/items', { params }),
  updateItemStatus: (id, status) => axiosClient.put(`/admin/items/${id}/status`, { status }),
  getClaims: (params) => axiosClient.get('/admin/claims', { params }),
  approveClaim: (id, remarks) => axiosClient.put(`/admin/claims/${id}/approve`, { remarks }),
  rejectClaim: (id, remarks) => axiosClient.put(`/admin/claims/${id}/reject`, { remarks }),
  getRecoveries: (params) => axiosClient.get('/admin/recoveries', { params }),
  verifyHandover: (itemId, confirmationDetails) =>
    axiosClient.post(`/admin/recoveries/${itemId}/handover`, { confirmationDetails }),
  closeRecovery: (itemId) => axiosClient.post(`/admin/recoveries/${itemId}/close`),
  getAnalytics: () => axiosClient.get('/admin/analytics'),
  getAuditLogs: (params) => axiosClient.get('/admin/audit-logs', { params }),
};
