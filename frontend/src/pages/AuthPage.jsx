import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import axios from 'axios'

const API = axios.create({ baseURL: '' })
const TOKEN_KEY = 'shadowbase.accessToken'
const USER_ID_KEY = 'shadowbase.userId'
const EMAIL_KEY = 'shadowbase.email'

export default function AuthPage() {
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const [mode, setMode] = useState(params.get('mode') || 'login')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [otp, setOtp] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [pendingEmail, setPendingEmail] = useState('')

  async function submit(event) {
    event.preventDefault(); setBusy(true); setError(''); setMessage('')
    try {
      let result
      if (mode === 'register') {
        result = await API.post('/api/auth/register', { email, password })
        setPendingEmail(email); setMode('verify'); setMessage(result.data.message)
      } else if (mode === 'verify') {
        result = await API.post('/api/auth/verify-email', { email: pendingEmail || email, otp })
        saveSession(result.data); navigate('/overview', { replace: true })
      } else if (mode === 'login') {
        result = await API.post('/api/auth/login', { email, password })
        saveSession(result.data); navigate('/overview', { replace: true })
      } else if (mode === 'forgot') {
        result = await API.post('/api/auth/forgot-password', { email }); setMessage(result.data.message); setMode('reset')
      } else if (mode === 'reset') {
        result = await API.post('/api/auth/reset-password', { email, otp, newPassword }); setMessage(result.data.message); setMode('login')
      }
    } catch (e) { setError(e?.response?.data?.message || e?.response?.data?.error || e.message || 'Request failed') }
    finally { setBusy(false) }
  }
  function saveSession(data) { localStorage.setItem(TOKEN_KEY, data.accessToken); localStorage.setItem(USER_ID_KEY, data.userId); localStorage.setItem(EMAIL_KEY, data.email); localStorage.setItem('shadowbase.useMock', 'false') }
  const heading = ({ login: 'Welcome back', register: 'Create your account', verify: 'Verify your email', forgot: 'Forgot password', reset: 'Set a new password' })[mode]
  return <div style={{minHeight:'100vh',display:'grid',placeItems:'center',padding:24,background:'radial-gradient(circle at 15% 10%,#1e293b,#080d18 55%)',color:'#e5e7eb'}}>
    <div style={{width:'min(440px,100%)',padding:32,border:'1px solid #334155',borderRadius:18,background:'#111827',boxShadow:'0 24px 80px #0008'}}>
      <div style={{fontSize:13,letterSpacing:3,color:'#93c5fd',fontWeight:800}}>SHADOWBASE</div><h1 style={{fontSize:28,margin:'18px 0 8px'}}>{heading}</h1><p style={{color:'#94a3b8',marginTop:0}}>Secure schema migration workspace</p>
      {message && <p role="status" style={{padding:12,borderRadius:8,background:'#064e3b',color:'#a7f3d0'}}>{message}</p>}
      {error && <p role="alert" style={{padding:12,borderRadius:8,background:'#7f1d1d',color:'#fecaca'}}>{error}</p>}
      <form onSubmit={submit} style={{display:'grid',gap:14}}>
        {mode !== 'verify' && <label style={label}>Email address<input style={field} type="email" required value={email} onChange={e=>setEmail(e.target.value)} autoComplete="email" /></label>}
        {(mode === 'login' || mode === 'register') && <label style={label}>Password<input style={field} type="password" required minLength={8} maxLength={72} value={password} onChange={e=>setPassword(e.target.value)} autoComplete={mode==='login'?'current-password':'new-password'} /></label>}
        {(mode === 'verify' || mode === 'reset') && <label style={label}>6-digit email OTP<input style={field} inputMode="numeric" pattern="[0-9]{6}" maxLength={6} required value={otp} onChange={e=>setOtp(e.target.value)} /></label>}
        {mode === 'reset' && <label style={label}>New password<input style={field} type="password" minLength={8} maxLength={72} required value={newPassword} onChange={e=>setNewPassword(e.target.value)} autoComplete="new-password" /></label>}
        <button disabled={busy} style={primary}>{busy?'Please wait…':({login:'Sign in',register:'Create account',verify:'Verify and continue',forgot:'Send reset OTP',reset:'Update password'})[mode]}</button>
      </form>
      <div style={{display:'flex',justifyContent:'space-between',flexWrap:'wrap',gap:12,marginTop:20,fontSize:13}}>
        {mode==='login' && <><button style={linkStyle} onClick={()=>{setMode('register');setError('');setMessage('')}}>Create account</button><button style={linkStyle} onClick={()=>{setMode('forgot');setError('');setMessage('')}}>Forgot password?</button></>}
        {mode==='register' && <button style={linkStyle} onClick={()=>setMode('login')}>Already registered? Sign in</button>}
        {mode==='verify' && <button style={linkStyle} onClick={async()=>{try{const r=await API.post('/api/auth/resend-otp',null,{params:{email:pendingEmail||email}});setMessage(r.data.message);setError('')}catch(e){setError(e?.response?.data?.message||e.message)}}}>Resend OTP</button>}
        {(mode==='forgot'||mode==='reset') && <button style={linkStyle} onClick={()=>setMode('login')}>Back to sign in</button>}
      </div>
      <p style={{fontSize:11,color:'#64748b',marginTop:26}}>Passwords are stored as BCrypt hashes. OTPs expire after 5 minutes and are single-use.</p>
    </div>
  </div>
}
const label={display:'grid',gap:7,fontSize:13,color:'#cbd5e1'}
const field={padding:'12px 13px',border:'1px solid #475569',borderRadius:8,background:'#0b1220',color:'#f8fafc',outline:'none'}
const primary={padding:13,border:0,borderRadius:8,background:'#2563eb',color:'white',fontWeight:700,cursor:'pointer',marginTop:5}
const linkStyle={border:0,background:'transparent',color:'#93c5fd',cursor:'pointer',padding:0}
