import { HeartPulse, PanelLeftClose, PanelLeftOpen, X } from 'lucide-react'
import { NavLink } from 'react-router-dom'

export default function Sidebar({ navItems, mobileOpen, onClose, collapsed, onToggleCollapse }) {
  const renderContent = (isCollapsed) => (
    <div className="flex h-full flex-col bg-navy text-slate-100">
      <div className={`flex h-16 items-center border-b border-white/10 ${isCollapsed ? 'justify-center' : 'justify-between px-5'}`}>
        <div className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-teal-500 text-white">
            <HeartPulse className="h-5 w-5" />
          </div>
          {!isCollapsed && <span className="text-lg font-bold text-white">PatientCare</span>}
        </div>
        {!isCollapsed && (
          <button
            onClick={onClose}
            aria-label="Close menu"
            className="rounded-lg p-1 text-slate-300 hover:bg-white/10 lg:hidden"
          >
            <X className="h-5 w-5" />
          </button>
        )}
      </div>

      <nav className="flex-1 space-y-1 p-3">
        {navItems.map((item) => {
          const Icon = item.icon
          return (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.to === '/'}
              onClick={onClose}
              title={isCollapsed ? item.label : undefined}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium ${
                  isCollapsed ? 'justify-center' : ''
                } ${
                  isActive
                    ? 'bg-teal-600 text-white'
                    : 'text-slate-300 hover:bg-white/10 hover:text-white'
                }`
              }
            >
              <Icon className="h-5 w-5 shrink-0" />
              <span className={isCollapsed ? 'sr-only' : ''}>{item.label}</span>
            </NavLink>
          )
        })}
      </nav>
    </div>
  )

  const ToggleIcon = collapsed ? PanelLeftOpen : PanelLeftClose

  return (
    <>
      {/* Desktop: always visible, can collapse */}
      <aside className={`hidden shrink-0 transition-[width] duration-200 lg:sticky lg:top-0 lg:flex lg:h-screen lg:flex-col ${collapsed ? 'w-20' : 'w-64'}`}>
        <div className="min-h-0 flex-1">{renderContent(collapsed)}</div>
        <button
          type="button"
          onClick={onToggleCollapse}
          aria-label={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}
          className="flex justify-center border-t border-white/10 bg-navy p-4 text-slate-300 hover:text-white"
        >
          <ToggleIcon className="h-5 w-5" />
        </button>
      </aside>

      {/* Mobile: drawer, always expanded */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div className="fixed inset-0 bg-slate-900/50" onClick={onClose} />
          <aside className="relative z-10 w-64">{renderContent(false)}</aside>
        </div>
      )}
    </>
  )
}