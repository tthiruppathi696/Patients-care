import api from './api';

export const getUsers = async () => (await api.get('/api/users')).data;
export const createUser = async (body) => (await api.post('/api/users', body)).data;
export const updateUserStatus = async (userId, status) =>
  (await api.patch(`/api/users/${userId}/status`, { status })).data;