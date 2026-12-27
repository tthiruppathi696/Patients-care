import { useState } from 'react';
import Button from '../common/Button';
import FormInput from '../common/FormInput';
import Modal from '../common/Modal';
import { useToast } from '../../hooks/useToast';
import { changePassword } from '../../services/authService';
import { getErrorMessage } from '../../utils/getErrorMessage';

export default function ChangePasswordModal({ onClose }) {
  const toast = useToast();
  const [form, setForm] = useState({ oldPassword: '', newPassword: '', confirm: '' });
  const [mismatch, setMismatch] = useState('');
  const [saving, setSaving] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    if (form.newPassword !== form.confirm) {
      setMismatch('Passwords do not match');
      return;
    }
    setMismatch('');
    setSaving(true);
    try {
      await changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword });
      toast.success('Password changed successfully');
      onClose();
    } catch (error) {
      toast.error(getErrorMessage(error));
      setSaving(false);
    }
  }

  const field = (name, label, props) => (
    <FormInput type="password" name={name} label={label} required value={form[name]}
      onChange={(e) => setForm({ ...form, [name]: e.target.value })} {...props} />
  );

  return (
    <Modal
      open
      title="Change password"
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose} disabled={saving}>Cancel</Button>
          <Button type="submit" form="password-form" loading={saving}>Save</Button>
        </>
      }
    >
      <form id="password-form" onSubmit={handleSubmit} className="space-y-3">
        {field('oldPassword', 'Current password', { autoComplete: 'current-password' })}
        {field('newPassword', 'New password', { minLength: 6, maxLength: 100, autoComplete: 'new-password' })}
        {field('confirm', 'Confirm new password', { error: mismatch, autoComplete: 'new-password' })}
      </form>
    </Modal>
  );
}