export default function FormInput({
  label,
  name,
  error,
  as = 'input',
  className = '',
  children,
  ...rest
}) {
  const Tag = as

  const base =
    'block w-full rounded-lg border bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:outline-none focus:ring-2 disabled:bg-slate-100 disabled:text-slate-500'
  const state = error
    ? 'border-rose-400 focus:ring-rose-200'
    : 'border-slate-300 focus:border-teal-600 focus:ring-teal-100'

  return (
    <div className={className}>
      {label && (
        <label htmlFor={name} className="mb-1 block text-sm font-medium text-slate-700">
          {label}
        </label>
      )}
      <Tag id={name} name={name} className={`${base} ${state}`} {...rest}>
        {children}
      </Tag>
      {error && <p className="mt-1 text-xs text-rose-600">{error}</p>}
    </div>
  )
}