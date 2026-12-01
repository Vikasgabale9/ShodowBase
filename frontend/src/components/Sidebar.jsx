import { useEffect, useState } from 'react'
import { NavLink, useLocation } from 'react-router-dom'
import { isMockMode, checkBackendHealth } from '../services/api.js'

const HEALTH_CHECK_INTERVAL_MS = 15000
const links = [
  { to: '/overview', label: 'Overview', icon: '◫', group: 'WORKSPACE' },
  { to: '/editor', label: 'SQL Workspace', icon: '⌘', group: 'WORKSPACE' },
  { to: '/sandboxes', label: 'Sandboxes', icon: '▱', group: 'WORKSPACE' },
  { to: '/datasources', label: 'Data Sources', icon: '◉', group: 'MANAGE' },
  { to: '/dashboard', label: 'Analytics', icon: '▥', group: 'MANAGE' },
  { to: '/settings', label: 'Settings', icon: '⚙', group: 'SYSTEM' },
]
const STATUS_INFO = {
  mock: { label: 'Mock mode', dot: 'status-dot grey' },
  checking: { label: 'Checking…', dot: 'status-dot grey' },
  online: { label: 'Backend online', dot: 'status-dot green' },
  offline: { label: 'Backend offline', dot: 'status-dot red' },
}

function Sidebar({ onOpenShortcuts }) {
  useLocation()
  const mock = isMockMode()
  const [health, setHealth] = useState('checking')

  useEffect(() => {
    if (mock) return undefined
    let stopped = false
    async function check() {
      const ok = await checkBackendHealth()
      if (!stopped) setHealth(ok ? 'online' : 'offline')
    }
    check()
    const timer = setInterval(check, HEALTH_CHECK_INTERVAL_MS)
    return () => { stopped = true; clearInterval(timer) }
  }, [mock])

  const status = STATUS_INFO[mock ? 'mock' : health]
  let lastGroup = ''

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <div className="brand-mark" aria-hidden="true"><span /><span /><span /></div>
        <div className="brand-copy">
          <h1 className="sidebar-title">Shadow<span>Base</span></h1>
          <p className="sidebar-subtitle">DATABASE CHANGE PLATFORM</p>
        </div>
      </div>

      <div className="sidebar-workspace">
        <span className="workspace-avatar">SB</span>
        <span className="workspace-copy"><strong>My Workspace</strong><small>Developer plan</small></span>
        <span className="workspace-chevron">⌄</span>
      </div>

      <nav className="sidebar-nav" aria-label="Main navigation">
        {links.map((link) => {
          const showGroup = link.group !== lastGroup
          lastGroup = link.group
          return (
            <div className="nav-item-wrap" key={link.to}>
              {showGroup && <div className="nav-group-label">{link.group}</div>}
              <NavLink to={link.to} className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
                <span className="nav-icon" aria-hidden="true">{link.icon}</span>
                <span>{link.label}</span>
                {link.to === '/sandboxes' && <span className="nav-count">3</span>}
              </NavLink>
            </div>
          )
        })}
      </nav>

      <div className="sidebar-bottom">
        <div className="sidebar-status-card" title={`Backend: ${status.label}`}>
          <span className={status.dot} />
          <span className="backend-status-label">{status.label}</span>
          <span className="status-pulse" />
        </div>
        <button className="sidebar-shortcuts" onClick={onOpenShortcuts}>
          <span>⌨</span> Keyboard shortcuts <kbd>?</kbd>
        </button>
        <div className="sidebar-profile">
          <div className="profile-avatar">VG</div>
          <div className="profile-copy"><strong>Developer</strong><small>Workspace member</small></div>
          <span className="profile-menu">···</span>
        </div>
      </div>
    </aside>
  )
}

export default Sidebar
