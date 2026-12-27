import api from './api';

export const getAppointments = async (params) => (await api.get('/api/appointments', { params })).data;
export const bookAppointment = async (body) => (await api.post('/api/appointments', body)).data;
export const setAppointmentStatus = async (id, status) =>
  (await api.patch(`/api/appointments/${id}/status`, { status })).data;
export const getAvailableSlots = async (doctorId, date) =>
  (await api.get(`/api/doctors/${doctorId}/available-slots`, { params: { date } })).data;