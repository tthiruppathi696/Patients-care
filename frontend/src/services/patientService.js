import api from './api';

export const getPatients = async (params) => (await api.get('/api/patients', { params })).data;
export const getPatient = async (id) => (await api.get(`/api/patients/${id}`)).data;
export const registerPatient = async (body) => (await api.post('/api/patients', body)).data;
export const updatePatient = async (id, body) => (await api.put(`/api/patients/${id}`, body)).data;