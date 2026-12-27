import { useEffect, useState } from 'react';
import BookingForm from '../components/appointments/BookingForm';
import DiagnosisForm from '../components/clinical/DiagnosisForm';
import PrescriptionModal from '../components/clinical/PrescriptionModal';
import Button from '../components/common/Button';
import ConfirmationDialog from '../components/common/ConfirmationDialog';
import DataTable from '../components/common/DataTable';
import FormInput from '../components/common/FormInput';
import StatusBadge from '../components/common/StatusBadge';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../hooks/useToast';
import { getAppointments, setAppointmentStatus } from '../services/appointmentService';
import { getErrorMessage } from '../utils/getErrorMessage';

export default function AppointmentsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const isDoctor = user.role === 'DOCTOR';
  const [query, setQuery] = useState({ date: '', status: '', page: 0 });
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [booking, setBooking] = useState(false);
  const [cancelTarget, setCancelTarget] = useState(null);
  const [busy, setBusy] = useState(false);
  const [diagnosisTarget, setDiagnosisTarget] = useState(null);
  const [prescriptionTarget, setPrescriptionTarget] = useState(null);

  useEffect(() => {
    let ignore = false;
    getAppointments({
      date: query.date || undefined,
      status: query.status || undefined,
      page: query.page,
      size: 10,
    })
      .then((result) => { if (!ignore) setData(result); })
      .catch((err) => { if (!ignore) setError(getErrorMessage(err)); });
    return () => { ignore = true; };
  }, [query]);

  function load(changes) {
    setData(null);
    setError('');
    setQuery({ ...query, ...changes });
  }

  async function changeStatus(appointment, status) {
    setBusy(true);
    try {
      await setAppointmentStatus(appointment.appointmentId, status);
      toast.success('Appointment updated');
      load({});
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setBusy(false);
      setCancelTarget(null);
    }
  }

  function actions(a) {
    const s = a.appointmentStatus;
    const canTreat = s === 'WAITING' || s === 'COMPLETED';
    const open = s === 'SCHEDULED' || s === 'WAITING';
    return (
      <div className="flex gap-2">
        {isDoctor && canTreat && (
          <Button variant="secondary" onClick={() => setDiagnosisTarget(a)}>Diagnosis</Button>
        )}
        {((isDoctor && canTreat) || user.role === 'ADMIN') && (
          <Button variant="secondary" onClick={() => setPrescriptionTarget(a)}>Prescription</Button>
        )}
        {isDoctor && s === 'WAITING' && (
          <Button disabled={busy} onClick={() => changeStatus(a, 'COMPLETED')}>Complete</Button>
        )}
        {!isDoctor && s === 'SCHEDULED' && (
          <Button disabled={busy} onClick={() => changeStatus(a, 'WAITING')}>Mark waiting</Button>
        )}
        {!isDoctor && open && (
          <Button variant="danger" disabled={busy} onClick={() => setCancelTarget(a)}>Cancel</Button>
        )}
      </div>
    );
  }

  const columns = [
    { key: 'appointmentDate', header: 'Date' },
    { key: 'appointmentTime', header: 'Time' },
    { key: 'patientName', header: 'Patient' },
    { key: 'doctorName', header: 'Doctor' },
    { key: 'appointmentStatus', header: 'Status', render: (a) => <StatusBadge status={a.appointmentStatus} /> },
    { key: 'actions', header: 'Actions', render: actions },
  ];

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-navy">Appointments</h1>
        {!isDoctor && <Button onClick={() => setBooking(true)}>Book appointment</Button>}
      </div>

      <div className="grid gap-3 sm:grid-cols-2 lg:max-w-xl">
        <FormInput type="date" name="filterDate" label="Date" value={query.date}
          onChange={(e) => load({ date: e.target.value, page: 0 })} />
        <FormInput as="select" name="filterStatus" label="Status" value={query.status}
          onChange={(e) => load({ status: e.target.value, page: 0 })}>
          <option value="">All</option>
          {['SCHEDULED', 'WAITING', 'COMPLETED', 'CANCELLED'].map((s) => (
            <option key={s} value={s}>{s}</option>
          ))}
        </FormInput>
      </div>

      {error ? (
        <div role="alert">
          <p className="text-rose-600">{error}</p>
          <Button variant="secondary" onClick={() => load({})}>Try again</Button>
        </div>
      ) : (
        <DataTable
          columns={columns}
          rows={data?.content ?? []}
          rowKey="appointmentId"
          loading={data === null}
          emptyMessage="No appointments found"
          pagination={data && {
            page: data.page,
            size: data.size,
            totalPages: data.totalPages,
            totalElements: data.totalElements,
            onPageChange: (page) => load({ page }),
          }}
        />
      )}

      {booking && (
        <BookingForm
          onClose={() => setBooking(false)}
          onBooked={() => { setBooking(false); load({ page: 0 }); }}
        />
      )}

      {diagnosisTarget && (
        <DiagnosisForm appointment={diagnosisTarget} onClose={() => setDiagnosisTarget(null)} />
      )}

      {prescriptionTarget && (
        <PrescriptionModal appointment={prescriptionTarget} onClose={() => setPrescriptionTarget(null)} />
      )}

      <ConfirmationDialog
        open={cancelTarget !== null}
        title="Cancel appointment?"
        message={`Cancel the appointment for ${cancelTarget?.patientName}?`}
        confirmLabel="Yes, cancel it"
        loading={busy}
        onConfirm={() => changeStatus(cancelTarget, 'CANCELLED')}
        onCancel={() => setCancelTarget(null)}
      />
    </div>
  );
}