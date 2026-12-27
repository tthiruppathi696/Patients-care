import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import MedicalHistorySection from '../components/clinical/MedicalHistorySection';
import Button from '../components/common/Button';
import StatusBadge from '../components/common/StatusBadge';
import PatientForm from '../components/patients/PatientForm';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../hooks/useToast';
import { getPatientReport } from '../services/clinicalService';
import { getPatient } from '../services/patientService';
import { getErrorMessage } from '../utils/getErrorMessage';

export default function PatientDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const toast = useToast();
  const [patient, setPatient] = useState(null);
  const [error, setError] = useState('');
  const [editing, setEditing] = useState(false);

  useEffect(() => {
    let ignore = false;
    getPatient(id)
      .then((result) => { if (!ignore) setPatient(result); })
      .catch((err) => { if (!ignore) setError(getErrorMessage(err)); });
    return () => { ignore = true; };
  }, [id]);

  async function downloadReport() {
    try {
      const blob = await getPatientReport(patient.patientId);
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `patient-${patient.patientCode}.pdf`;
      link.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  const rows = patient && [
    ['Patient ID', patient.patientCode],
    ['Date of birth', patient.dateOfBirth],
    ['Age', patient.age],
    ['Gender', patient.gender],
    ['Contact', patient.contact],
    ['Email', patient.email],
    ['Address', patient.address],
    ['Registered', patient.registrationDate],
  ];

  return (
    <div className="space-y-4">
      <Link className="inline-block text-teal-700 hover:underline" to="/patients">
        Back to patients
      </Link>

      {error && <p role="alert" className="text-rose-600">{error}</p>}
      {!error && !patient && <p>Loading patient...</p>}

      {patient && (
        <div className="rounded-2xl border border-slate-200 bg-white p-5">
          <div className="mb-4 flex flex-wrap items-center gap-3">
            <h1 className="text-2xl font-bold text-navy">{patient.patientName}</h1>
            <StatusBadge status={patient.status} />
            <Button variant="secondary" onClick={downloadReport}>Download PDF</Button>
            {user.role !== 'DOCTOR' && (
              <Button variant="secondary" onClick={() => setEditing(true)}>Edit</Button>
            )}
          </div>
          <dl className="grid gap-3 sm:grid-cols-2">
            {rows.map(([label, value]) => (
              <div key={label}>
                <dt className="text-sm text-slate-500">{label}</dt>
                <dd className="break-words">{value || (value === 0 ? 0 : '-')}</dd>
              </div>
            ))}
          </dl>
        </div>
      )}

      {patient && user.role !== 'RECEPTIONIST' && (
        <MedicalHistorySection key={patient.patientId} patientId={patient.patientId} />
      )}

      {editing && patient && (
        <PatientForm
          patient={patient}
          onClose={() => setEditing(false)}
          onSaved={(saved) => {
            setPatient(saved);
            setEditing(false);
          }}
        />
      )}
    </div>
  );
}