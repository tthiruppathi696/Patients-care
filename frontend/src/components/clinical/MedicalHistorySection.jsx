import { useEffect, useState } from 'react';
import Button from '../common/Button';
import ClinicalForm from './ClinicalForm';
import { useAuth } from '../../hooks/useAuth';
import { addHistoryEntry, getMedicalHistory } from '../../services/clinicalService';
import { getErrorMessage } from '../../utils/getErrorMessage';

export default function MedicalHistorySection({ patientId }) {
  const { user } = useAuth();
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [reload, setReload] = useState(0);
  const [adding, setAdding] = useState(false);

  useEffect(() => {
    let ignore = false;
    getMedicalHistory(patientId)
      .then((result) => { if (!ignore) setData(result); })
      .catch((err) => { if (!ignore) setError(getErrorMessage(err)); });
    return () => { ignore = true; };
  }, [patientId, reload]);

  const fields = [
    { name: 'disease', label: 'Disease', required: true, maxLength: 150 },
    { name: 'diagnosis', label: 'Diagnosis (optional)', as: 'textarea', maxLength: 2000 },
    { name: 'treatment', label: 'Treatment (optional)', as: 'textarea', maxLength: 2000 },
    { name: 'visitDate', label: 'Visit date (optional)', type: 'date', max: new Date().toLocaleDateString('en-CA') },
  ];

  return (
    <section className="rounded-2xl border border-slate-200 bg-white p-5">
      <div className="flex items-center justify-between gap-3">
        <h2 className="text-lg font-bold text-navy">Medical history</h2>
        {user.role === 'DOCTOR' && data && <Button onClick={() => setAdding(true)}>Add entry</Button>}
      </div>

      {error && <p role="alert" className="mt-2 text-rose-600">{error}</p>}
      {!error && !data && <p className="mt-2 text-sm">Loading history...</p>}

      {data && (
        <>
          {data.history.length === 0 && <p className="mt-2 text-sm">No history entries.</p>}
          <ul className="divide-y divide-slate-100">
            {data.history.map((h) => (
              <li key={h.historyId} className="py-2 text-sm break-words">
                <p className="font-medium">{h.disease} · {h.visitDate}</p>
                <p>Diagnosis: {h.diagnosis || '-'}</p>
                <p>Treatment: {h.treatment || '-'}</p>
              </li>
            ))}
          </ul>

          <h3 className="mt-4 font-semibold text-navy">Previous consultations</h3>
          {data.consultations.length === 0 && <p className="text-sm">No consultations yet.</p>}
          <ul className="divide-y divide-slate-100">
            {data.consultations.map((c) => (
              <li key={c.diagnosisId} className="py-2 text-sm break-words">
                <p className="font-medium">{c.appointmentDate} · {c.doctorName}</p>
                <p>Diagnosis: {c.diagnosisDetails}</p>
                <p>Treatment: {c.treatmentDetails || '-'}</p>
              </li>
            ))}
          </ul>
        </>
      )}

      {adding && (
        <ClinicalForm
          title="Add history entry"
          fields={fields}
          onClose={() => setAdding(false)}
          onSave={async (form) => {
            await addHistoryEntry(patientId, { ...form, visitDate: form.visitDate || null });
            setAdding(false);
            setReload((n) => n + 1);
          }}
        />
      )}
    </section>
  );
}