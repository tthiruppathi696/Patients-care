import { LayoutDashboard, Users } from 'lucide-react'
import { useState } from 'react'

import { Outlet } from 'react-router-dom'
import Sidebar from './Sidebar'
import TopNavbar from './TopNavbar'
import { CalendarCheck } from 'lucide-react';
import { useAuth } from '../../hooks/useAuth'
import { ROLE_HOME } from '../../utils/roles'
import { Stethoscope } from 'lucide-react';
import { UserCog } from 'lucide-react';


function getNavItems(role) {
  const items = [
    { label: 'Dashboard', to: ROLE_HOME[role] ?? '/', icon: LayoutDashboard },
    { label: 'Patients', to: '/patients', icon: Users },
    { label: 'Appointments', to: '/appointments', icon: CalendarCheck },
  ];
  if (role === 'ADMIN') items.push({ label: 'Doctors', to: '/doctors', icon: Stethoscope });
  if (role === 'ADMIN') items.push({ label: 'Receptionists', to: '/receptionists', icon: UserCog });
  return items;
  
}


export default function DashboardLayout() {
  const [collapsed, setCollapsed] = useState(false)
  const [mobileOpen, setMobileOpen] = useState(false)
  const { user } = useAuth()
  const navItems = getNavItems(user.role)

  return (
    <div className="flex min-h-screen bg-slate-50">
       <Sidebar
        navItems={navItems}
        mobileOpen={mobileOpen}
        onClose={() => setMobileOpen(false)}
        collapsed={collapsed}
        onToggleCollapse={() => setCollapsed((value) => !value)}
      />
      <div className="flex min-w-0 flex-1 flex-col">
        <TopNavbar onOpenMenu={() => setMobileOpen(true)} />
        <main className="flex-1 p-4 sm:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}