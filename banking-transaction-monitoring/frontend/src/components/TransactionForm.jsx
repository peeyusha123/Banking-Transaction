import React, { useState } from 'react'
import api from '../services/api'

export default function TransactionForm() {
  const [fromAccountId, setFromAccountId] = useState('')
  const [toAccountId, setToAccountId] = useState('')
  const [amount, setAmount] = useState('')
  const [description, setDescription] = useState('')
  const [deviceFingerprint, setDeviceFingerprint] = useState('')
  const [ipAddress, setIpAddress] = useState('')
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setResult(null)
    try {
      const payload = {
        fromAccountId: Number(fromAccountId),
        toAccountId: Number(toAccountId),
        amount: Number(amount),
        description,
        deviceFingerprint,
        ipAddress
      }
      const res = await api.post('/api/transactions/initiate', payload)
      setResult({ success: true, data: res.data })
    } catch (err) {
      setResult({ success: false, error: err.response?.data || err.message })
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={submit} style={{ display: 'grid', gap: 8 }}>
      <label>From Account ID
        <input value={fromAccountId} onChange={e=>setFromAccountId(e.target.value)} required />
      </label>
      <label>To Account ID
        <input value={toAccountId} onChange={e=>setToAccountId(e.target.value)} required />
      </label>
      <label>Amount
        <input type="number" step="0.01" value={amount} onChange={e=>setAmount(e.target.value)} required />
      </label>
      <label>Description
        <input value={description} onChange={e=>setDescription(e.target.value)} />
      </label>
      <label>Device Fingerprint
        <input value={deviceFingerprint} onChange={e=>setDeviceFingerprint(e.target.value)} />
      </label>
      <label>IP Address
        <input value={ipAddress} onChange={e=>setIpAddress(e.target.value)} />
      </label>
      <button type="submit" disabled={loading}>{loading? 'Sending...' : 'Send Transaction'}</button>

      {result && (
        <pre style={{ background: '#f6f8fa', padding: 8, marginTop: 8 }}>
          {JSON.stringify(result, null, 2)}
        </pre>
      )}
    </form>
  )
}
