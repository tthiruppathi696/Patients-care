import { useState } from 'react';
import Button from '../common/Button';
import FormInput from '../common/FormInput';
import Modal from '../common/Modal';
import { useToast } from '../../hooks/useToast';
import { registerPatient, updatePatient } from '../../services/patientService';
import { getErrorMessage } from '../../utils/getErrorMessage';

const toGender = (g) => (g ? g.charAt(0).toUpperCase() + g.slice(1).toLowerCase() : '');

export default function PatientForm({ patient, onClose, onSaved }) {
  const toast = useToast();
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    patientName: patient?.patientName ?? '',
    dateOfBirth: patient?.dateOfBirth ?? '',
    gender: toGender(patient?.gender),
    contact: patient?.contact ?? '',
    email: patient?.email ?? '',
    address: patient?.address ?? '',
  });

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    try {
      const saved = patient
        ? await updatePatient(patient.patientId, form)
        : await registerPatient(form);
      toast.success(patient ? 'Patient updated' : 'Patient registered');
      onSaved(saved);
    } catch (error) {
      toast.error(getErrorMessage(error));
      setSaving(false);
    }
  }

  const field = (name, label, props) => (
    <FormInput
      name={name}
      label={label}
      value={form[name]}
      onChange={(e) => setForm({ ...form, [name]: e.target.value })}
      {...props}
    />
  );

  return (
    <Modal
      open
      title={patient ? 'Edit patient' : 'Register patient'}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose} disabled={saving}>Cancel</Button>
          <Button type="submit" form="patient-form" loading={saving}>Save</Button>
        </>
      }
    >
      <form id="patient-form" onSubmit={handleSubmit} className="space-y-3">
        {field('patientName', 'Patient name', { required: true, maxLength: 100 })}
        {field('dateOfBirth', 'Date of birth', { type: 'date', required: true, max: new Date().toLocaleDateString('en-CA') })}
        {field('gender', 'Gender (optional)', {
          as: 'select',
          children: ['', 'Male', 'Female', 'Other'].map((g) => (
            <option key={g} value={g}>{g || 'Select'}</option>
          )),
        })}
        {field('contact', 'Contact', { required: true, pattern: '\\+?[0-9]{7,15}', title: '7 to 15 digits, optional leading +' })}
        {field('email', 'Email (optional)', { type: 'email', maxLength: 100 })}
        {field('address', 'Address (optional)', { as: 'textarea', rows: 3, maxLength: 255 })}
      </form>
    </Modal>
  );
}