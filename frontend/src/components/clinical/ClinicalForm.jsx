import { useState } from 'react';
import Button from '../common/Button';
import FormInput from '../common/FormInput';
import Modal from '../common/Modal';
import { useToast } from '../../hooks/useToast';
import { getErrorMessage } from '../../utils/getErrorMessage';

export default function ClinicalForm({ title, fields, initial = {}, onSave, onClose }) {
  const toast = useToast();
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState(() =>
    Object.fromEntries(fields.map((f) => [f.name, initial[f.name] ?? '']))
  );

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    try {
      await onSave(form);
      toast.success('Saved');
    } catch (error) {
      toast.error(getErrorMessage(error));
      setSaving(false);
    }
  }

  return (
    <Modal
      open
      title={title}
      onClose={onClose}
      footer={
        <>
          <Button variant="secondary" onClick={onClose} disabled={saving}>Cancel</Button>
          <Button type="submit" form="clinical-form" loading={saving}>Save</Button>
        </>
      }
    >
      <form id="clinical-form" onSubmit={handleSubmit} className="space-y-3">
        {fields.map(({ name, ...props }) => (
          <FormInput key={name} name={name} value={form[name]}
            onChange={(e) => setForm({ ...form, [name]: e.target.value })} {...props} />
        ))}
      </form>
    </Modal>
  );
}