import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Button from '../components/common/Button';
import DataTable from '../components/common/DataTable';
import FormInput from '../components/common/FormInput';
import PatientForm from '../components/patients/PatientForm';
import { useAuth } from '../hooks/useAuth';
import { getPatients } from '../services/patientService';
import { getErrorMessage } from '../utils/getErrorMessage';

export default function PatientsPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [text, setText] = useState('');
  const [query, setQuery] = useState({ search: '', page: 0 });
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [adding, setAdding] = useState(false);

  useEffect(() => {
    let ignore = false;
    getPatients({ search: query.search, page: query.page, size: 10 })
      .then((result) => {
        if (!ignore) setData(result);
      })
      .catch((err) => {
        if (!ignore) setError(getErrorMessage(err));
      });
    return () => {
      ignore = true;
    };
  }, [query]);

  // a new query object always reloads, even with the same values
  function load(search, page) {
    setData(null);
    setError('');
    setQuery({ search, page });
  }

  function handleSearch(e) {
    e.preventDefault();
    load(text.trim(), 0);
  }

  const columns = [
    { key: 'patientCode', header: 'ID' },
    {
      key: 'patientName',
      header: 'Name',
      render: (p) => (
        <Link className="font-medium text-teal-700 hover:underline" to={`/patients/${p.patientId}`}>
          {p.patientName}
        </Link>
      ),
    },
    { key: 'age', header: 'Age' },
    { key: 'gender', header: 'Gender', render: (p) => p.gender || '-' },
    { key: 'contact', header: 'Contact' },
    { key: 'registrationDate', header: 'Registered' },
  ];

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-navy">Patients</h1>
        {user.role !== 'DOCTOR' && <Button onClick={() => setAdding(true)}>Register patient</Button>}
      </div>

      {adding && (
        <PatientForm
          onClose={() => setAdding(false)}
          onSaved={(saved) => navigate(`/patients/${saved.patientId}`)}
        />
      )}

      <form onSubmit={handleSearch} className="flex gap-2">
        <FormInput
          name="search"
          aria-label="Search patients"
          placeholder="Search patients"
          value={text}
          onChange={(e) => setText(e.target.value)}
          className="min-w-0 flex-1 sm:max-w-sm"
        />
        <Button type="submit">Search</Button>
      </form>

      {error ? (
        <div role="alert">
          <p className="text-rose-600">{error}</p>
          <Button variant="secondary" onClick={() => load(query.search, query.page)}>Try again</Button>
        </div>
      ) : (
        <DataTable
          columns={columns}
          rows={data?.content ?? []}
          rowKey="patientId"
          loading={data === null}
          emptyMessage="No patients found"
          pagination={data && {
            page: data.page,
            size: data.size,
            totalPages: data.totalPages,
            totalElements: data.totalElements,
            onPageChange: (page) => load(query.search, page),
          }}
        />
      )}
    </div>
  );
}