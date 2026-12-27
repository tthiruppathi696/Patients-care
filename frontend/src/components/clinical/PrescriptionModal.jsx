import { useEffect, useState } from 'react';
import Button from '../common/Button';
import FormInput from '../common/FormInput';
import Modal from '../common/Modal';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { createPrescription, getPrescription } from '../../services/clinicalService';
import { getErrorMessage } from '../../utils/getErrorMessage';

const EMPTY = { medicineDetails: '', dosage: '', instructions: '' };

export default function PrescriptionModal({ appointment, onClose }) {
  const { user } = useAuth();
  const toast = useToast();
  const isDoctor = user.role === 'DOCTOR';
  const [saved, setSaved] = useState(null);
  const [error, setError] = useState('');
  const [rows, setRows] = useState([EMPTY]);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    let ignore = false;
    getPrescription(appointment.appointmentId)
      .then((data) => { if (!ignore) setSaved(data.medicines); })
      .catch((err) => { if (!ignore) setError(getErrorMessage(err)); });
    return () => { ignore = true; };
  }, [appointment]);

  function change(index, name, value) {
    setRows(rows.map((row, i) => (i === index ? { ...row, [name]: value } : row)));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    try {
      await createPrescription({ appointmentId: appointment.appointmentId, medicines: rows });
      toast.success('Prescription saved');
      onClose();
    } catch (err) {
      toast.error(getErrorMessage(err));
      setSaving(false);
    }
  }

  return (
    <Modal
      open
      title={`Prescription: ${appointment.patientName}`}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose} disabled={saving}>Close</Button>
          {isDoctor && <Button type="submit" form="prescription-form" loading={saving}>Save</Button>}
        </>
      }
    >
      {error && <p role="alert" className="text-rose-600">{error}</p>}
      {!error && !saved && <p className="text-sm">Loading...</p>}
      {saved?.length === 0 && <p className="text-sm">No medicines saved yet.</p>}
      <ul className="divide-y divide-slate-100">
        {saved?.map((m) => (
          <li key={m.prescriptionId} className="py-2 text-sm break-words">
            <p className="font-medium">{m.medicineDetails}</p>
            <p>{m.dosage || '-'} · {m.instructions || '-'}</p>
          </li>
        ))}
      </ul>

      {isDoctor && (
        <form id="prescription-form" onSubmit={handleSubmit} className="mt-3 space-y-3">
          {rows.map((row, i) => (
            <div key={i} className="space-y-2 rounded-lg border border-slate-200 p-3">
              <FormInput name={`medicine${i}`} label="Medicine" required maxLength={255}
                value={row.medicineDetails} onChange={(e) => change(i, 'medicineDetails', e.target.value)} />
              <FormInput name={`dosage${i}`} label="Dosage (optional)" maxLength={100}
                value={row.dosage} onChange={(e) => change(i, 'dosage', e.target.value)} />
              <FormInput name={`instructions${i}`} label="Instructions (optional)" maxLength={1000}
                value={row.instructions} onChange={(e) => change(i, 'instructions', e.target.value)} />
              {rows.length > 1 && (
                <Button variant="secondary" onClick={() => setRows(rows.filter((_, n) => n !== i))}>Remove</Button>
              )}
            </div>
          ))}
          <Button variant="secondary" disabled={rows.length >= 20} onClick={() => setRows([...rows, EMPTY])}>
            Add medicine
          </Button>
        </form>
      )}
    </Modal>
  );
}