import React, { useState } from 'react'
import api, { setAuthToken } from '../services/api'

export default function AuthForm(){
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [msg, setMsg] = useState(null)

  const submit = async (e) => {
    e.preventDefault()
    try{
      const res = await api.post('/api/auth/login', { username, password })
      const token = res.data.token
      localStorage.setItem('bt_token', token)
      setAuthToken(token)
      setMsg('Logged in')
    }catch(err){
      setMsg('Login failed')
    }
  }

  return (
    <form onSubmit={submit} style={{display:'grid', gap:8}}>
      <label>Username<input value={username} onChange={e=>setUsername(e.target.value)} /></label>
      <label>Password<input type="password" value={password} onChange={e=>setPassword(e.target.value)} /></label>
      <button>Login</button>
      {msg && <div>{msg}</div>}
    </form>
  )
}
