import { useEffect, useState } from 'react';
import { Bar, BarChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { getAdminDashboard } from '../services/dashboardService';

function Card({ title, children }) {
  return (
    <section className="min-w-0 rounded-xl border border-slate-200 bg-white p-4">
      <h2 className="mb-3 font-semibold text-navy">{title}</h2>
      {children}
    </section>
  );
}

export default function AdminDashboardPage() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    let ignore = false;
    getAdminDashboard()
      .then((result) => {
        if (!ignore) setData(result);
      })
      .catch(() => {
        if (!ignore) setError('Could not load the dashboard.');
      });
    return () => {
      ignore = true;
    };
  }, [attempt]);

  function retry() {
    setError('');
    setAttempt((value) => value + 1);
  }

  if (error) {
    return (
      <div role="alert">
        <p className="text-red-700">{error}</p>
        <button type="button" onClick={retry} className="mt-2 rounded border px-3 py-2">
          Try again
        </button>
      </div>
    );
  }

  if (!data) return <p>Loading dashboard...</p>;

  const counts = [
    ['Active patients', data.totalPatients],
    ['Doctors', data.totalDoctors],
    ['Active receptionists', data.totalReceptionists],
    ["Today's appointments", data.todaysAppointments],
  ];
  const chartData = Object.entries(data.appointmentStats).map(([status, total]) => ({ status, total }));

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold text-navy">Admin Dashboard</h1>

      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
        {counts.map(([label, value]) => (
          <div key={label} className="rounded-xl border border-slate-200 bg-white p-4">
            <p className="text-sm text-slate-500">{label}</p>
            <p className="text-2xl font-bold text-navy">{value}</p>
          </div>
        ))}
      </div>

      <Card title="Appointments by status">
        <div className="h-64">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={chartData}>
              <XAxis dataKey="status" tick={{ fontSize: 10 }} interval={0} />
              <YAxis allowDecimals={false} width={32} />
              <Tooltip />
              <Bar dataKey="total" fill="#0d9488" />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </Card>

      <div className="grid gap-4 lg:grid-cols-2">
        <Card title="Recent registrations">
          {data.recentRegistrations.length === 0 && <p className="text-sm">No patients yet.</p>}
          <ul className="divide-y divide-slate-100">
            {data.recentRegistrations.map((p) => (
              <li key={p.patientId} className="py-2 text-sm">
                <p className="font-medium">{p.patientName}</p>
                <p className="text-slate-500">
                  {p.patientCode} · {p.age} yrs · {p.gender} · {p.registrationDate}
                </p>
              </li>
            ))}
          </ul>
        </Card>

        <Card title="Recent appointments">
          {data.recentAppointments.length === 0 && <p className="text-sm">No appointments yet.</p>}
          <ul className="divide-y divide-slate-100">
            {data.recentAppointments.map((a) => (
              <li key={a.appointmentId} className="py-2 text-sm">
                <p className="font-medium">{a.patientName} with {a.doctorName}</p>
                <p className="text-slate-500">
                  {a.appointmentDate} · {a.appointmentTime} · {a.appointmentStatus}
                </p>
              </li>
            ))}
          </ul>
        </Card>
      </div>
    </div>
  );
}