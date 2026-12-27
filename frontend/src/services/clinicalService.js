

import api from './api';

export const getMedicalHistory = async (patientId) =>
  (await api.get(`/api/patients/${patientId}/medical-history`)).data;
export const addHistoryEntry = async (patientId, body) =>
  (await api.post(`/api/patients/${patientId}/medical-history`, body)).data;
export const createDiagnosis = async (body) => (await api.post('/api/diagnoses', body)).data;
export const updateDiagnosis = async (id, body) => (await api.put(`/api/diagnoses/${id}`, body)).data;
export const getPrescription = async (appointmentId) =>
  (await api.get('/api/prescriptions', { params: { appointmentId } })).data;
export const createPrescription = async (body) => (await api.post('/api/prescriptions', body)).data;
export const getPatientReport = async (patientId) =>
  (await api.get(`/api/reports/patients/${patientId}/pdf`, { responseType: 'blob' })).data;