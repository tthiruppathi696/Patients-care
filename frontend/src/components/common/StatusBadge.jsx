const styles = {
  SCHEDULED: 'bg-sky-50 text-sky-700 ring-sky-200',
  WAITING: 'bg-amber-50 text-amber-700 ring-amber-200',
  COMPLETED: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
  CANCELLED: 'bg-rose-50 text-rose-700 ring-rose-200',
  ACTIVE: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
  INACTIVE: 'bg-slate-100 text-slate-600 ring-slate-200',
  ADMIN: 'bg-indigo-50 text-indigo-700 ring-indigo-200',
  RECEPTIONIST: 'bg-teal-50 text-teal-700 ring-teal-200',
  DOCTOR: 'bg-violet-50 text-violet-700 ring-violet-200',
}

const fallback = 'bg-slate-100 text-slate-600 ring-slate-200'

function toLabel(value) {
  return value.charAt(0) + value.slice(1).toLowerCase()
}

export default function StatusBadge({ status }) {
  if (!status) return null

  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold ring-1 ring-inset ${
        styles[status] ?? fallback
      }`}
    >
      {toLabel(status)}
    </span>
  )
}