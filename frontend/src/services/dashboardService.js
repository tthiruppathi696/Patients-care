import api from './api';

export const getAdminDashboard = async () => (await api.get('/api/dashboard/admin')).data;
export const getReceptionistDashboard = async () => (await api.get('/api/dashboard/receptionist')).data;
export const getDoctorDashboard = async () => (await api.get('/api/dashboard/doctor')).data;