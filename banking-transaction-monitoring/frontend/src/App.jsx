import React from 'react'
import TransactionForm from './components/TransactionForm'
import FlaggedList from './components/FlaggedList'
import AuthForm from './components/AuthForm'

export default function App() {
  return (
    <div style={{ maxWidth: 960, margin: '24px auto', fontFamily: 'Arial, sans-serif' }}>
      <h1>Banking Transaction Monitoring</h1>
      <section style={{ display: 'flex', gap: 24 }}>
          <div style={{ flex: 1 }}>
          <h2>Initiate Transaction</h2>
            <TransactionForm />
            <hr />
            <AuthForm />
        </div>
        <div style={{ flex: 1 }}>
          <h2>Flagged Transactions</h2>
          <FlaggedList />
        </div>
      </section>
    </div>
  )
}
