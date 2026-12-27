import api from './api';

export const getDoctors = async () => (await api.get('/api/doctors')).data;
export const createDoctor = async (body) => (await api.post('/api/doctors', body)).data;
export const updateDoctor = async (id, body) => (await api.put(`/api/doctors/${id}`, body)).data;
export const setUserStatus = async (userId, status) =>
  (await api.patch(`/api/users/${userId}/status`, { status })).data;