import { useEffect, useMemo, useState } from 'react'

const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
const emptyLead = { companyName: '', contactName: '', email: '', phone: '', industry: '', employeeCount: '', location: '', status: 'New' }
const commonIndustries = ['Software', 'Healthcare', 'Finance', 'Manufacturing', 'Logistics', 'Education', 'Professional Services', 'Design']
const statuses = ['New', 'Contacted', 'Qualified', 'Unqualified']

export default function App() {
  const [theme, setTheme] = useState(() => localStorage.getItem('smartlead-theme') === 'dark' ? 'dark' : 'light')
  const [leads, setLeads] = useState([])
  const [stats, setStats] = useState({ totalLeads: 0, highQualityLeads: 0, duplicateLeads: 0, averageScore: 0 })
  const [query, setQuery] = useState('')
  const [industry, setIndustry] = useState('')
  const [scoreBand, setScoreBand] = useState('')
  const [modal, setModal] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(emptyLead)
  const [notice, setNotice] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => { localStorage.setItem('smartlead-theme', theme) }, [theme])

  const params = useMemo(() => {
    const p = new URLSearchParams()
    if (query.trim()) p.set('q', query.trim())
    if (industry) p.set('industry', industry)
    if (scoreBand === 'medium') { p.set('minScore', '50'); p.set('maxScore', '69') }
    if (scoreBand === 'high') p.set('minScore', '70')
    return p.toString()
  }, [query, industry, scoreBand])

  async function load() {
    try {
      const [leadResponse, statsResponse] = await Promise.all([
        fetch(`${API}/leads?${params}`), fetch(`${API}/dashboard/stats`),
      ])
      if (!leadResponse.ok || !statsResponse.ok) throw new Error('Could not load leads from the API.')
      setLeads(await leadResponse.json())
      setStats(await statsResponse.json())
      setNotice('')
    } catch {
      setNotice('Cannot reach the API. Start the Spring Boot service and refresh.')
    } finally { setLoading(false) }
  }

  useEffect(() => {
    const timer = setTimeout(load, 160)
    return () => clearTimeout(timer)
  }, [params])

  function addLead() { setEditing(null); setForm(emptyLead); setModal(true) }
  function editLead(lead) { setEditing(lead); setForm({ ...lead }); setModal(true) }

  async function saveLead(event) {
    event.preventDefault()
    const payload = { ...form, employeeCount: Number(form.employeeCount) }
    try {
      const check = await fetch(`${API}/leads/duplicate-check?email=${encodeURIComponent(form.email)}`).then(r => r.json())
      if (check.duplicate && check.lead.id !== editing?.id) {
        setNotice(`Duplicate email: this address is already used by ${check.lead.companyName}.`)
        return
      }
      const response = await fetch(`${API}/leads${editing ? `/${editing.id}` : ''}`, {
        method: editing ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload),
      })
      const result = await response.json().catch(() => ({}))
      if (!response.ok) throw new Error(result.message || 'Unable to save lead.')
      setModal(false)
      setNotice(editing ? 'Lead updated.' : 'Lead added.')
      await load()
    } catch (error) { setNotice(error.message) }
  }

  async function deleteLead(lead) {
    if (!window.confirm(`Delete ${lead.companyName}?`)) return
    try {
      const response = await fetch(`${API}/leads/${lead.id}`, { method: 'DELETE' })
      if (!response.ok) throw new Error('Unable to delete lead.')
      setNotice('Lead deleted.')
      await load()
    } catch (error) { setNotice(error.message) }
  }

  function exportCsv() { window.location.href = `${API}/leads/export${params ? `?${params}` : ''}` }

  const industries = [...new Set([...commonIndustries, ...leads.map(lead => lead.industry)])].sort()
  const cards = [
    ['Total leads', stats.totalLeads, 'All saved prospects'],
    ['High quality leads', stats.highQualityLeads, 'Score of 70 or higher'],
    ['Duplicate records', stats.duplicateLeads, 'Unique email rule enforced'],
    ['Average lead score', stats.averageScore, 'Out of 100 points'],
  ]

  return <div className="app-shell" data-theme={theme}>
    <header className="app-header"><a className="brand" href="#top"><span className="brand-mark">S</span><span>Smart Lead Finder</span></a><div className="header-actions"><button className="button outline theme-toggle" onClick={() => setTheme(theme === 'light' ? 'dark' : 'light')} aria-label={`Switch to ${theme === 'light' ? 'dark' : 'light'} theme`}><span>{theme === 'light' ? '☾' : '☀'}</span><span>{theme === 'light' ? 'Dark mode' : 'Light mode'}</span></button><button className="button primary" onClick={addLead}>＋ Add lead</button></div></header>
    <main className="page" id="top">
      <section className="page-title"><div><h1>Lead overview</h1><p>Search, evaluate and manage your potential customers.</p></div></section>
      {notice && <div className={`notice ${notice.startsWith('Cannot') ? 'error' : ''}`} role="status"><span>{notice.startsWith('Duplicate') ? '!' : '✓'}</span>{notice}<button onClick={() => setNotice('')} aria-label="Dismiss message">×</button></div>}
      <section className="stats-grid" aria-label="Lead summary">{cards.map(([label, value, caption]) => <article className="stat-card" key={label}><span>{label}</span><strong>{value}</strong><small>{caption}</small></article>)}</section>
      <section className="section-heading"><div><h2>Leads</h2><p>Scores are calculated from industry fit and company size.</p></div><button className="button outline" onClick={exportCsv}>↓ Export CSV</button></section>
      <section className="table-card" aria-label="Lead management">
        <div className="filters"><label className="search"><span>⌕</span><input value={query} onChange={e => setQuery(e.target.value)} placeholder="Search company name" aria-label="Search company name"/></label>
          <select value={industry} onChange={e => setIndustry(e.target.value)} aria-label="Filter by industry"><option value="">All industries</option>{industries.map(value => <option key={value}>{value}</option>)}</select>
          <select value={scoreBand} onChange={e => setScoreBand(e.target.value)} aria-label="Filter by score"><option value="">All scores</option><option value="high">High · 70+</option><option value="medium">Medium · 50–69</option></select>
          <button className="filter-button" onClick={() => { setQuery(''); setIndustry(''); setScoreBand('') }}>Clear filters</button>
        </div>
        <div className="table-wrap"><table><thead><tr><th>COMPANY</th><th>INDUSTRY</th><th>EMPLOYEES</th><th>LEAD SCORE</th><th>STATUS</th><th>ACTIONS</th></tr></thead><tbody>
          {loading ? <tr><td colSpan="6" className="empty">Loading leads…</td></tr> : leads.length ? leads.map(lead => <tr key={lead.id}>
            <td><div className="company"><div className="company-logo">{lead.companyName.slice(0, 1)}</div><div><b>{lead.companyName}</b><small>{lead.contactName} · {lead.email}</small></div></div></td>
            <td><span className="industry-tag">{lead.industry}</span></td><td>{Number(lead.employeeCount).toLocaleString()}</td>
            <td><div className="score"><div className="score-line"><b>{lead.score}</b><span>/ 100</span></div><div className="meter"><i style={{ width: `${lead.score}%` }}/></div><details className="score-details"><summary>Why this score?</summary><small>{lead.scoreExplanation}</small></details></div></td>
            <td><span className={`status ${lead.status.toLowerCase()}`}><i/>{lead.status}</span></td>
            <td><div className="row-actions"><button onClick={() => editLead(lead)}>Edit</button><button onClick={() => deleteLead(lead)}>Delete</button></div></td>
          </tr>) : <tr><td colSpan="6" className="empty">No leads match these filters.</td></tr>}
        </tbody></table></div>
        <div className="table-footer">Showing <b>{leads.length}</b> matching lead{leads.length === 1 ? '' : 's'} <span>Sorted by lead score, highest first</span></div>
      </section>
    </main>
    {modal && <div className="overlay" onMouseDown={event => event.target === event.currentTarget && setModal(false)}><form className="dialog" onSubmit={saveLead}>
      <div className="dialog-head"><div><h2>{editing ? 'Edit lead' : 'Add lead'}</h2><p>Lead score is calculated from industry and employee count.</p></div><button type="button" className="close" onClick={() => setModal(false)} aria-label="Close">×</button></div>
      <div className="form-grid">
        <label className="wide">Company name<input required maxLength="140" value={form.companyName} onChange={e => setForm({ ...form, companyName: e.target.value })}/></label>
        <label>Contact name<input required value={form.contactName} onChange={e => setForm({ ...form, contactName: e.target.value })}/></label>
        <label>Email address<input required type="email" value={form.email} onChange={e => setForm({ ...form, email: e.target.value })}/></label>
        <label>Industry<input required list="industry-options" value={form.industry} onChange={e => setForm({ ...form, industry: e.target.value })}/><datalist id="industry-options">{industries.map(value => <option key={value} value={value}/>)}</datalist></label>
        <label>Employee count<input required type="number" min="1" max="10000000" value={form.employeeCount} onChange={e => setForm({ ...form, employeeCount: e.target.value })}/></label>
        <label>Location<input value={form.location || ''} onChange={e => setForm({ ...form, location: e.target.value })}/></label>
        <label>Status<select value={form.status} onChange={e => setForm({ ...form, status: e.target.value })}>{statuses.map(value => <option key={value}>{value}</option>)}</select></label>
        <label className="wide">Phone (optional)<input value={form.phone || ''} onChange={e => setForm({ ...form, phone: e.target.value })}/></label>
      </div>
      <div className="dialog-actions"><button type="button" className="button outline" onClick={() => setModal(false)}>Cancel</button><button className="button primary">{editing ? 'Save changes' : 'Add lead'}</button></div>
    </form></div>}
  </div>
}
