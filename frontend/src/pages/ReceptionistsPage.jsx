import { useEffect, useState } from 'react';
import Button from '../components/common/Button';
import ConfirmationDialog from '../components/common/ConfirmationDialog';
import DataTable from '../components/common/DataTable';
import FormInput from '../components/common/FormInput';
import Modal from '../components/common/Modal';
import StatusBadge from '../components/common/StatusBadge';
import { useToast } from '../hooks/useToast';
import { createUser, getUsers, updateUserStatus } from '../services/userService';
import { getErrorMessage } from '../utils/getErrorMessage';

const EMPTY = { fullName: '', username: '', password: '' };

export default function ReceptionistsPage() {
  const toast = useToast();
  const [users, setUsers] = useState(null);
  const [loadError, setLoadError] = useState('');
  const [reload, setReload] = useState(0);
  const [form, setForm] = useState(null); // null means the modal is closed
  const [saving, setSaving] = useState(false);
  const [target, setTarget] = useState(null);
  const [changing, setChanging] = useState(false);

  useEffect(() => {
    let ignore = false;
    getUsers()
      .then((data) => {
        if (ignore) return;
        setUsers(data.filter((u) => u.role === 'RECEPTIONIST'));
        setLoadError('');
      })
      .catch((error) => {
        if (!ignore) setLoadError(getErrorMessage(error));
      });
    return () => {
      ignore = true;
    };
  }, [reload]);

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    try {
      await createUser({ ...form, role: 'RECEPTIONIST' });
      toast.success('Receptionist added');
      setForm(null);
      setReload((value) => value + 1);
    } catch (error) {
      toast.error(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  }

  const isActive = target?.status === 'ACTIVE';

  async function handleStatusChange() {
    setChanging(true);
    try {
      await updateUserStatus(target.userId, isActive ? 'INACTIVE' : 'ACTIVE');
      toast.success(isActive ? 'Receptionist deactivated' : 'Receptionist activated');
      setTarget(null);
      setReload((value) => value + 1);
    } catch (error) {
      toast.error(getErrorMessage(error));
    } finally {
      setChanging(false);
    }
  }

  const columns = [
    { key: 'fullName', header: 'Full name' },
    { key: 'username', header: 'Username' },
    { key: 'status', header: 'Status', render: (u) => <StatusBadge status={u.status} /> },
    {
      key: 'actions',
      header: 'Actions',
      render: (u) => (
        <Button variant={u.status === 'ACTIVE' ? 'danger' : 'primary'} onClick={() => setTarget(u)}>
          {u.status === 'ACTIVE' ? 'Deactivate' : 'Activate'}
        </Button>
      ),
    },
  ];

  const field = (name, label, props) => (
    <FormInput name={name} label={label} value={form[name]} onChange={handleChange} {...props} />
  );

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-navy">Receptionists</h1>
        <Button onClick={() => setForm(EMPTY)}>Add receptionist</Button>
      </div>

      {loadError ? (
        <div role="alert">
          <p className="text-rose-600">{loadError}</p>
          <Button variant="secondary" onClick={() => setReload((value) => value + 1)}>Try again</Button>
        </div>
      ) : (
        <DataTable
          columns={columns}
          rows={users ?? []}
          rowKey="userId"
          loading={users === null}
          emptyMessage="No receptionists yet"
        />
      )}

      <Modal
        open={form !== null}
        title="Add receptionist"
        onClose={() => setForm(null)}
        footer={
          <>
            <Button variant="secondary" onClick={() => setForm(null)} disabled={saving}>Cancel</Button>
            <Button type="submit" form="receptionist-form" loading={saving}>Save</Button>
          </>
        }
      >
        {form && (
          <form id="receptionist-form" onSubmit={handleSubmit} className="space-y-3">
            {field('fullName', 'Full name', { required: true, maxLength: 100 })}
            {field('username', 'Username', { required: true, maxLength: 100 })}
            {field('password', 'Password', { type: 'password', required: true, minLength: 6, maxLength: 100, autoComplete: 'new-password' })}
          </form>
        )}
      </Modal>

      <ConfirmationDialog
        open={target !== null}
        title={isActive ? 'Deactivate receptionist?' : 'Activate receptionist?'}
        message={`${isActive ? 'Deactivate' : 'Activate'} the login for ${target?.fullName}?`}
        confirmLabel={isActive ? 'Deactivate' : 'Activate'}
        variant={isActive ? 'danger' : 'primary'}
        loading={changing}
        onConfirm={handleStatusChange}
        onCancel={() => setTarget(null)}
      />
    </div>
  );
}