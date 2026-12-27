import { useEffect, useState } from 'react';
import Button from '../components/common/Button';
import ConfirmationDialog from '../components/common/ConfirmationDialog';
import DataTable from '../components/common/DataTable';
import FormInput from '../components/common/FormInput';
import Modal from '../components/common/Modal';
import StatusBadge from '../components/common/StatusBadge';
import { useToast } from '../hooks/useToast';
import { createDoctor, getDoctors, setUserStatus, updateDoctor } from '../services/doctorService';
import { getErrorMessage } from '../utils/getErrorMessage';

const EMPTY = { username: '', password: '', doctorName: '', specialization: '', contact: '', email: '' };

export default function DoctorsPage() {
  const toast = useToast();
  const [doctors, setDoctors] = useState(null);
  const [loadError, setLoadError] = useState('');
  const [reload, setReload] = useState(0);
  const [form, setForm] = useState(null); // null means the modal is closed
  const [editingId, setEditingId] = useState(null);
  const [saving, setSaving] = useState(false);
  const [statusTarget, setStatusTarget] = useState(null);
  const [changing, setChanging] = useState(false);

  useEffect(() => {
    let ignore = false;
    getDoctors()
      .then((data) => {
        if (ignore) return;
        setDoctors(data);
        setLoadError('');
      })
      .catch((error) => {
        if (!ignore) setLoadError(getErrorMessage(error));
      });
    return () => {
      ignore = true;
    };
  }, [reload]);

  function openAdd() {
    setEditingId(null);
    setForm(EMPTY);
  }

  function openEdit(doctor) {
    setEditingId(doctor.doctorId);
    setForm({
      ...EMPTY,
      doctorName: doctor.doctorName,
      specialization: doctor.specialization,
      contact: doctor.contact ?? '',
      email: doctor.email ?? '',
    });
  }

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    const { username, password, ...profile } = form;
    try {
      if (editingId === null) {
        await createDoctor({ username, password, ...profile });
        toast.success('Doctor added');
      } else {
        await updateDoctor(editingId, profile);
        toast.success('Doctor updated');
      }
      setForm(null);
      setReload((value) => value + 1);
    } catch (error) {
      toast.error(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  const isActive = statusTarget?.loginStatus === 'ACTIVE';

  async function handleStatusChange() {
    setChanging(true);
    try {
      await setUserStatus(statusTarget.userId, isActive ? 'INACTIVE' : 'ACTIVE');
      toast.success(isActive ? 'Doctor deactivated' : 'Doctor activated');
      setStatusTarget(null);
      setReload((value) => value + 1);
    } catch (error) {
      toast.error(getErrorMessage(error));
    } finally {
      setChanging(false);
    }
  }

  const columns = [
    { key: 'doctorName', header: 'Name' },
    { key: 'specialization', header: 'Specialization' },
    { key: 'username', header: 'Username' },
    { key: 'contact', header: 'Contact', render: (d) => d.contact ?? '-' },
    { key: 'email', header: 'Email', render: (d) => d.email ?? '-' },
    { key: 'loginStatus', header: 'Login', render: (d) => <StatusBadge status={d.loginStatus} /> },
    {
      key: 'actions',
      header: 'Actions',
      render: (d) => (
        <div className="flex gap-2">
          <Button variant="secondary" onClick={() => openEdit(d)}>Edit</Button>
          <Button
            variant={d.loginStatus === 'ACTIVE' ? 'danger' : 'primary'}
            onClick={() => setStatusTarget(d)}
          >
            {d.loginStatus === 'ACTIVE' ? 'Deactivate' : 'Activate'}
          </Button>
        </div>
      ),
    },
  ];

  const field = (name, label, props) => (
    <FormInput name={name} label={label} value={form[name]} onChange={handleChange} {...props} />
  );

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-navy">Doctors</h1>
        <Button onClick={openAdd}>Add doctor</Button>
      </div>

      {loadError ? (
        <div role="alert">
          <p className="text-rose-600">{loadError}</p>
          <Button variant="secondary" onClick={() => setReload((value) => value + 1)}>Try again</Button>
        </div>
      ) : (
        <DataTable
          columns={columns}
          rows={doctors ?? []}
          rowKey="doctorId"
          loading={doctors === null}
          emptyMessage="No doctors yet"
        />
      )}

      <Modal
        open={form !== null}
        title={editingId === null ? 'Add doctor' : 'Edit doctor'}
        onClose={() => setForm(null)}
        footer={
          <>
            <Button variant="secondary" onClick={() => setForm(null)} disabled={saving}>Cancel</Button>
            <Button type="submit" form="doctor-form" loading={saving}>Save</Button>
          </>
        }
      >
        {form && (
          <form id="doctor-form" onSubmit={handleSubmit} className="space-y-3">
            {editingId === null && (
              <>
                {field('username', 'Username', { required: true, maxLength: 100 })}
                {field('password', 'Password', { type: 'password', required: true, minLength: 6, maxLength: 100, autoComplete: 'new-password' })}
              </>
            )}
            {field('doctorName', 'Doctor name', { required: true, maxLength: 100 })}
            {field('specialization', 'Specialization', { required: true, maxLength: 100 })}
            {field('contact', 'Contact (optional)', { pattern: '\\+?[0-9]{7,15}', title: '7 to 15 digits, optional leading +' })}
            {field('email', 'Email (optional)', { type: 'email', maxLength: 100 })}
          </form>
        )}
      </Modal>

      <ConfirmationDialog
        open={statusTarget !== null}
        title={isActive ? 'Deactivate doctor?' : 'Activate doctor?'}
        message={`${isActive ? 'Deactivate' : 'Activate'} the login for ${statusTarget?.doctorName}?`}
        confirmLabel={isActive ? 'Deactivate' : 'Activate'}
        variant={isActive ? 'danger' : 'primary'}
        loading={changing}
        onConfirm={handleStatusChange}
        onCancel={() => setStatusTarget(null)}
      />
    </div>
  );
}