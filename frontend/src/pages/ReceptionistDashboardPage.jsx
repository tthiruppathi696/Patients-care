import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Button from '../components/common/Button';
import StatusBadge from '../components/common/StatusBadge';
import { getReceptionistDashboard } from '../services/dashboardService';
import { getErrorMessage } from '../utils/getErrorMessage';

export default function ReceptionistDashboardPage() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    let ignore = false;
    getReceptionistDashboard()
      .then((result) => {
        if (!ignore) setData(result);
      })
      .catch((err) => {
        if (!ignore) setError(getErrorMessage(err));
      });
    return () => {
      ignore = true;
    };
  }, [attempt]);

  if (error) {
    return (
      <div role="alert">
        <p className="text-rose-600">{error}</p>
        <Button variant="secondary" onClick={() => { setError(''); setAttempt((n) => n + 1); }}>
          Try again
        </Button>
      </div>
    );
  }

  if (!data) return <p>Loading dashboard...</p>;

  const counts = [
    ["Today's registrations", data.todaysRegistrations],
    ["Today's appointments", data.todaysAppointments],
    ['Waiting patients', data.waitingPatients],
    ['Active patients', data.totalRegistrations],
  ];

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold text-navy">Reception Dashboard</h1>

      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        {counts.map(([label, value]) => (
          <div key={label} className="rounded-xl border border-slate-200 bg-white p-4">
            <p className="text-sm text-slate-500">{label}</p>
            <p className="text-2xl font-bold text-navy">{value}</p>
          </div>
        ))}
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <section className="min-w-0 rounded-xl border border-slate-200 bg-white p-4">
          <h2 className="mb-2 font-semibold text-navy">Recent registrations</h2>
          {data.recentRegistrations.length === 0 && <p className="text-sm">No patients yet.</p>}
          <ul className="divide-y divide-slate-100">
            {data.recentRegistrations.map((p) => (
              <li key={p.patientId} className="py-2 text-sm">
                <Link className="font-medium text-teal-700 hover:underline" to={`/patients/${p.patientId}`}>
                  {p.patientName}
                </Link>
                <p className="text-slate-500">{p.patientCode} · {p.registrationDate}</p>
              </li>
            ))}
          </ul>
        </section>

        <section className="min-w-0 rounded-xl border border-slate-200 bg-white p-4">
          <h2 className="mb-2 font-semibold text-navy">Upcoming appointments</h2>
          {data.upcomingAppointments.length === 0 && <p className="text-sm">No upcoming appointments.</p>}
          <ul className="divide-y divide-slate-100">
            {data.upcomingAppointments.map((a) => (
              <li key={a.appointmentId} className="flex items-start justify-between gap-3 py-2 text-sm">
                <div className="min-w-0">
                  <p className="font-medium">{a.patientName} with {a.doctorName}</p>
                  <p className="text-slate-500">{a.appointmentDate} · {a.appointmentTime}</p>
                </div>
                <StatusBadge status={a.appointmentStatus} />
              </li>
            ))}
          </ul>
        </section>
      </div>
    </div>
  );
}