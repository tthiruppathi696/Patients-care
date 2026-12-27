import { CalendarCheck, Clock, Users } from 'lucide-react'
import StatCard from '../components/common/StatCard'


export default function HomePage() {
  return (
    <div>
      <h1 className="text-2xl font-bold text-slate-900">Home</h1>
      <p className="mt-1 text-slate-500">Phase 1: practice page</p>

      <div className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <StatCard title="Total Patients" value="120" icon={Users} />
        <StatCard title="Today's Appointments" value="8" icon={CalendarCheck} />
        <StatCard title="Waiting" value="3" icon={Clock} />
      </div>


    </div>
  )
}