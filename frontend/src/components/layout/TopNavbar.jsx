import { KeyRound, LogOut, Menu } from 'lucide-react'
import { useState } from 'react'
import { useAuth } from '../../hooks/useAuth'
import ChangePasswordModal from '../auth/ChangePasswordModal'
import Button from '../common/Button'

export default function TopNavbar({ onOpenMenu }) {
  const { user, logout } = useAuth()
  const [changing, setChanging] = useState(false)

  return (
    <>
      <header className="sticky top-0 z-30 flex h-16 items-center gap-3 border-b border-slate-200 bg-white px-4 sm:px-6">
        <button
          onClick={onOpenMenu}
          aria-label="Open menu"
          className="rounded-lg border border-slate-200 p-2 text-slate-600 hover:bg-slate-50 lg:hidden"
        >
          <Menu className="h-5 w-5" />
        </button>

        <div className="ml-auto min-w-0 text-right">
          <p className="truncate text-sm font-semibold text-navy">{user.fullName}</p>
          <p className="text-xs text-slate-500">{user.role}</p>
        </div>
        <Button variant="secondary" onClick={() => setChanging(true)}>
          <KeyRound className="h-4 w-4" />
          <span className="sr-only sm:not-sr-only">Change password</span>
        </Button>
        <Button variant="secondary" onClick={logout}>
          <LogOut className="h-4 w-4" />
          <span className="sr-only sm:not-sr-only">Logout</span>
        </Button>
      </header>

      {changing && <ChangePasswordModal onClose={() => setChanging(false)} />}
    </>
  )
}