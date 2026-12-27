import { useEffect, useState } from 'react';
import Button from '../common/Button';
import FormInput from '../common/FormInput';
import Modal from '../common/Modal';
import { useToast } from '../../hooks/useToast';
import { bookAppointment, getAvailableSlots } from '../../services/appointmentService';
import { getDoctors } from '../../services/doctorService';
import { getPatients } from '../../services/patientService';
import { getErrorMessage } from '../../utils/getErrorMessage';

export default function BookingForm({ onClose, onBooked }) {
  const toast = useToast();
  const [text, setText] = useState('');
  const [search, setSearch] = useState('');
  const [patients, setPatients] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [patientId, setPatientId] = useState('');
  const [doctorId, setDoctorId] = useState('');
  const [date, setDate] = useState('');
  const [time, setTime] = useState('');
  const [slotResult, setSlotResult] = useState({ key: '', slots: [] });
  const [version, setVersion] = useState(0);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    let ignore = false;
    getPatients({ search, page: 0, size: 10 })
      .then((data) => { if (!ignore) setPatients(data.content); })
      .catch((err) => { if (!ignore) toast.error(getErrorMessage(err)); });
    return () => { ignore = true; };
  }, [search, toast]);

  useEffect(() => {
    let ignore = false;
    getDoctors()
      .then((data) => { if (!ignore) setDoctors(data.filter((d) => d.loginStatus === 'ACTIVE')); })
      .catch((err) => { if (!ignore) toast.error(getErrorMessage(err)); });
    return () => { ignore = true; };
  }, [toast]);

  const slotKey = doctorId && date ? `${doctorId}|${date}|${version}` : '';

  useEffect(() => {
    if (!slotKey) return;
    let ignore = false;
    getAvailableSlots(doctorId, date)
      .then((data) => { if (!ignore) setSlotResult({ key: slotKey, slots: data.availableSlots }); })
      .catch((err) => {
        if (ignore) return;
        setSlotResult({ key: slotKey, slots: [] });
        toast.error(getErrorMessage(err));
      });
    return () => { ignore = true; };
  }, [slotKey, doctorId, date, toast]);

  const loadingSlots = slotKey !== '' && slotResult.key !== slotKey;
  const slots = slotKey && !loadingSlots ? slotResult.slots : [];

  function findPatients() {
    setPatientId('');
    setSearch(text.trim());
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    try {
      await bookAppointment({
        patientId: Number(patientId),
        doctorId: Number(doctorId),
        appointmentDate: date,
        appointmentTime: time,
      });
      toast.success('Appointment booked');
      onBooked();
    } catch (error) {
      toast.error(getErrorMessage(error));
      setTime('');
      setVersion((n) => n + 1);
      setSaving(false);
    }
  }

  return (
    <Modal
      open
      title="Book appointment"
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose} disabled={saving}>Close</Button>
          <Button type="submit" form="booking-form" loading={saving}>Book</Button>
        </>
      }
    >
      <form id="booking-form" onSubmit={handleSubmit} className="space-y-3">
        <div className="flex items-end gap-2">
          <FormInput
            name="patientSearch"
            label="Find patient"
            className="min-w-0 flex-1"
            value={text}
            onChange={(e) => setText(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') {
                e.preventDefault();
                findPatients();
              }
            }}
          />
          <Button variant="secondary" onClick={findPatients}>Search</Button>
        </div>

        <FormInput as="select" name="patientId" label="Patient" required value={patientId} onChange={(e) => setPatientId(e.target.value)}>
          <option value="">Select patient</option>
          {patients.map((p) => (
            <option key={p.patientId} value={p.patientId}>{p.patientName} ({p.patientCode})</option>
          ))}
        </FormInput>

        <FormInput as="select" name="doctorId" label="Doctor" required value={doctorId}
          onChange={(e) => { setDoctorId(e.target.value); setTime(''); }}>
          <option value="">Select doctor</option>
          {doctors.map((d) => (
            <option key={d.doctorId} value={d.doctorId}>{d.doctorName} - {d.specialization}</option>
          ))}
        </FormInput>

        <FormInput type="date" name="date" label="Date" required value={date}
          min={new Date().toLocaleDateString('en-CA')}
          onChange={(e) => { setDate(e.target.value); setTime(''); }} />

        <FormInput as="select" name="time" label="Time" required value={time} disabled={slots.length === 0}
          onChange={(e) => setTime(e.target.value)}>
          <option value="">
            {loadingSlots ? 'Loading...' : slotKey && slots.length === 0 ? 'No free slots' : 'Select time'}
          </option>
          {slots.map((slot) => <option key={slot} value={slot}>{slot}</option>)}
        </FormInput>
      </form>
    </Modal>
  );
}