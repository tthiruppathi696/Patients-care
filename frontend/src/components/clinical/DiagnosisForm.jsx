import { useEffect, useState } from 'react';
import ClinicalForm from './ClinicalForm';
import { useToast } from '../../hooks/useToast';
import { createDiagnosis, getMedicalHistory, updateDiagnosis } from '../../services/clinicalService';
import { getErrorMessage } from '../../utils/getErrorMessage';

const FIELDS = [
  { name: 'diagnosisDetails', label: 'Diagnosis', as: 'textarea', rows: 4, required: true, maxLength: 2000 },
  { name: 'treatmentDetails', label: 'Treatment (optional)', as: 'textarea', rows: 4, maxLength: 2000 },
];

export default function DiagnosisForm({ appointment, onClose }) {
  const toast = useToast();
  const [existing, setExisting] = useState(undefined); // undefined = still loading

  useEffect(() => {
    let ignore = false;
    getMedicalHistory(appointment.patientId)
      .then((data) => {
        if (ignore) return;
        const found = data.consultations.find((c) => c.appointmentId === appointment.appointmentId);
        setExisting(found ?? null);
      })
      .catch((err) => {
        if (ignore) return;
        toast.error(getErrorMessage(err));
        onClose();
      });
    return () => { ignore = true; };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [appointment]);

  if (existing === undefined) return null;

  return (
    <ClinicalForm
      title={`Diagnosis: ${appointment.patientName}`}
      fields={FIELDS}
      initial={existing ?? {}}
      onClose={onClose}
      onSave={async (form) => {
        if (existing) await updateDiagnosis(existing.diagnosisId, form);
        else await createDiagnosis({ appointmentId: appointment.appointmentId, ...form });
        onClose();
      }}
    />
  );
}