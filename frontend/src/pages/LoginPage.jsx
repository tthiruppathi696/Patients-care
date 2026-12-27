
import { HeartPulse } from 'lucide-react'
import { useState } from 'react'
import Button from '../components/common/Button'
import FormInput from '../components/common/FormInput'
import { useAuth } from '../hooks/useAuth'
import { getErrorMessage } from '../utils/getErrorMessage'
import { Navigate } from 'react-router-dom';
import { ROLE_HOME } from '../utils/roles';

export default function LoginPage() {
  const { login, user } = useAuth()

  const [form, setForm] = useState({ username: '', password: '' })
  const [errors, setErrors] = useState({})
  const [showPassword, setShowPassword] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [formError, setFormError] = useState('')
  const [result, setResult] = useState(null)

  function handleChange(e) {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  async function handleSubmit(e) {
    e.preventDefault()

    const newErrors = {}
    if (!form.username.trim()) newErrors.username = 'Username is required'
    if (!form.password) newErrors.password = 'Password is required'

    setErrors(newErrors)
    if (Object.keys(newErrors).length > 0) return

    setFormError('')
    setResult(null)
    setSubmitting(true)

    try {
      const data = await login(form.username.trim(), form.password)
      setResult(data)
    } catch (error) {
      setFormError(getErrorMessage(error))
    } finally {
      setSubmitting(false)
    }
  }
  if (user && ROLE_HOME[user.role]) {
  return <Navigate to={ROLE_HOME[user.role]} replace />;
}

  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-50 p-4">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">

        <div className="flex flex-col items-center text-center">
          <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-navy text-white">
            <HeartPulse className="h-6 w-6" />
          </div>
          <h1 className="mt-4 text-2xl font-bold text-slate-900">
            Sign in to PatientCare
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Use your hospital account
          </p>
        </div>

        {/* Temporary session display */}
        {user && (
          <p className="mt-4 text-center text-sm text-teal-700">
            Session: {user.fullName} ({user.role})
          </p>
        )}

        {formError && (
          <div
            role="alert"
            className="mt-5 rounded-lg border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700"
          >
            {formError}
          </div>
        )}

        {result && (
          <div className="mt-5 rounded-lg border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm text-emerald-700">
            Login successful. Role: {result.role}, name: {result.fullName}.
            (Temporary message, the token is not stored yet.)
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <FormInput
            label="Username"
            name="username"
            value={form.username}
            onChange={handleChange}
            error={errors.username}
            autoComplete="username"
          />

          <FormInput
            label="Password"
            name="password"
            type={showPassword ? 'text' : 'password'}
            value={form.password}
            onChange={handleChange}
            error={errors.password}
            autoComplete="current-password"
          />

          <label className="flex items-center gap-2 text-sm text-slate-600">
            <input
              type="checkbox"
              checked={showPassword}
              onChange={(e) => setShowPassword(e.target.checked)}
              className="h-4 w-4 rounded border-slate-300 text-teal-600"
            />
            Show password
          </label>

          <Button type="submit" className="w-full" loading={submitting}>
            Sign in
          </Button>
        </form>
      </div>
    </div>
  )
}
