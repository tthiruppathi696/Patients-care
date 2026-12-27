import { Link } from 'react-router-dom'

export default function NotFoundPage() {
  return (
    <div>
      <h1 className="text-2xl font-bold text-slate-900">Page not found</h1>
      <Link className="mt-4 inline-block text-teal-700 hover:underline" to="/">
        Go to home
      </Link>
    </div>
  )
}