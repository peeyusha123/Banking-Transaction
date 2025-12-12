import React, { useEffect, useState } from 'react'
import api from '../services/api'

export default function FlaggedList(){
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  useEffect(()=>{
    const fetch = async ()=>{
      setLoading(true)
      try{
        const res = await api.get('/api/transactions/flagged')
        setItems(res.data.transactions || [])
      }catch(err){
        setError(err.response?.data || err.message)
      }finally{setLoading(false)}
    }
    fetch()
  },[])

  if(loading) return <div>Loading...</div>
  if(error) return <div style={{color:'red'}}>Error: {JSON.stringify(error)}</div>
  if(items.length===0) return <div>No flagged transactions</div>

  return (
    <div style={{display:'grid', gap:8}}>
      {items.map(tx => (
        <div key={tx.transactionId} style={{border:'1px solid #ddd', padding:8}}>
          <div><strong>{tx.transactionId}</strong> — {tx.status}</div>
          <div>From: {tx.fromAccountId} → To: {tx.toAccountId}</div>
          <div>Amount: {tx.amount} {tx.currency}</div>
          <div>Risk: {tx.riskLevel} ({tx.suspicionScore})</div>
          <div>Flag Reason: {tx.flagReason}</div>
        </div>
      ))}
    </div>
  )
}
