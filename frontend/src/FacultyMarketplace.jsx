import React, { useEffect, useMemo, useRef, useState } from 'react';
import { Check, Clock3, GraduationCap, MessageCircle, Plus, Send, ShieldCheck, UserRound, X } from 'lucide-react';
import { apiRequest } from './cms.js';

export function FacultyMarketplace({ api, faculty, copy, authUser, onLogin, onRegister }) {
  const [consultation, setConsultation] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [dashboard, setDashboard] = useState(false);
  const [historyOpen, setHistoryOpen] = useState(false);
  const [history, setHistory] = useState([]);
  const [requests, setRequests] = useState([]);
  const isFaculty = authUser?.roles?.includes('FACULTY');
  const isStudent = authUser?.roles?.includes('STUDENT');

  async function loadHistory(){try{setHistory(await apiRequest(`${api}/consultations/history`,{credentials:'include'}));setHistoryOpen(true);}catch(e){setError(e.message);}}

  useEffect(() => {
    if (!consultation?.id || ['COMPLETED', 'CANCELLED', 'EXPIRED', 'FAILED'].includes(consultation.status)) return;
    const poll = async () => {
      try {
        const next = await apiRequest(`${api}/consultations/${consultation.id}`, { credentials: 'include' });
        setConsultation(next);
      } catch (e) { setError(e.message); }
    };
    const id = window.setInterval(poll, 2500);
    return () => window.clearInterval(id);
  }, [api, consultation?.id, consultation?.status]);

  async function start(facultyProfile) {
    if (!authUser) { onLogin(); return; }
    if (!authUser.roles?.includes('STUDENT')) { setError('Sign in with a student account to request a consultation.'); return; }
    setBusy(true); setError('');
    try {
      const next = await apiRequest(`${api}/consultations/request`, {
        method: 'POST', credentials: 'include', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ facultyId: facultyProfile.id, topic: 'Student consultation' }),
      });
      setConsultation(next);
    } catch (e) {
      if (e.message === 'consultation_already_open') {
        try {
          const rows = await apiRequest(`${api}/consultations/history`, { credentials: 'include' });
          const existing = rows.find(row => String(row.facultyId) === String(facultyProfile.id) && ['REQUESTED','ACTIVE_FREE','ACTIVE_PAID','PAYMENT_REQUIRED'].includes(row.status));
          if (existing) setConsultation(existing);
          else setError('A consultation with this faculty is already open. Check My consultations to continue.');
        } catch { setError('A consultation with this faculty is already open. Check My consultations to continue.'); }
      } else setError(e.message);
    }
    finally { setBusy(false); }
  }

  async function accept(id) {
    setBusy(true); setError('');
    try { const next=await apiRequest(`${api}/consultations/${id}/accept`, { method: 'POST', credentials: 'include' }); setConsultation(next); setDashboard(false); await loadRequests(); }
    catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  async function loadRequests() {
    try { setRequests(await apiRequest(`${api}/faculty/consultation-requests`, { credentials: 'include' })); }
    catch (e) { setError(e.message); }
  }

  async function end(id) {
    setBusy(true); setError('');
    try { const next=await apiRequest(`${api}/consultations/${id}/end`, { method: 'POST', credentials: 'include' }); setConsultation(next); }
    catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  async function continuePaid(id) {
    setBusy(true); setError('');
    try {
      const next=await apiRequest(`${api}/consultations/${id}/continue-paid`, { method: 'POST', credentials: 'include', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ consent: true }) });
      setConsultation(next);
    } catch (e) { setError(e.message === 'wallet_balance_too_low' ? 'Add consultation credits before choosing paid time. No charge was made.' : e.message); }
    finally { setBusy(false); }
  }

  const facultyCards = faculty.filter((profile) => profile.status === 'Approved');
  return <>
    <section className="section faculty-section" id="faculty">
      <div className="section-head"><div><div className="eyebrow eyebrow-light">{copy.faculty?.eyebrow}</div><h2>{copy.faculty?.heading}<br/><em>{copy.faculty?.highlight}</em></h2><p>{copy.faculty?.description}</p></div>
        <div className="faculty-actions">{isStudent&&<button type="button" className="button button-light" onClick={loadHistory}>My consultations</button>}{isFaculty && <button type="button" className="button button-light" onClick={() => { setDashboard(true); loadRequests(); }}>Faculty dashboard</button>}<button type="button" className="button button-dark" onClick={onRegister}>{copy.faculty?.buttonLabel} <Plus size={15}/></button></div>
      </div>
      {error && !consultation && <p className="faculty-error" role="alert">{error}</p>}
      <div className="faculty-grid">{facultyCards.map((person) => <article className="faculty-card" key={person.id}>
        {person.profilePhotoUrl ? <img className="faculty-photo" src={person.profilePhotoUrl} alt={person.name} onError={(e) => { e.currentTarget.hidden = true; }} /> : <div className="faculty-avatar"><GraduationCap/></div>}
        <b>{person.name}</b><span className="verified-badge"><ShieldCheck size={13}/> Verified faculty</span><span>{person.college} · {person.designation}</span>
        <small>{person.qualification} · {person.experience} years · {person.subject}</small><p>{person.about}</p>
        <div className="faculty-rate">₹{person.rate} <small>per 15 minutes</small></div>
        <button type="button" className="button button-blue" disabled={busy} onClick={() => start(person)}>{busy ? 'Sending request…' : 'Start free 3 min'}</button>
      </article>)}{!facultyCards.length && <div className="empty">No faculty profiles are approved yet. Profiles appear after an administrator verifies the faculty member.</div>}</div>
    </section>
    <section className="guidance-cta"><div><div className="eyebrow">{copy.guidance?.eyebrow}</div><h2>{copy.guidance?.heading}</h2><p>{copy.guidance?.description}</p></div><button className="button button-white" onClick={() => onLogin()}><MessageCircle size={15}/> Sign in for guidance</button></section>
    {consultation && <ConsultationDialog api={api} consultation={consultation} authUser={authUser} busy={busy} error={error} onClose={() => { setConsultation(null); setError(''); }} onEnd={() => end(consultation.id)} onContinue={() => continuePaid(consultation.id)} />}
    {dashboard && <FacultyDashboard api={api} requests={requests} busy={busy} error={error} onAccept={accept} onReload={loadRequests} close={() => setDashboard(false)} />}
    {historyOpen&&<ConsultationHistory history={history} close={()=>setHistoryOpen(false)} open={(row)=>{setConsultation(row);setHistoryOpen(false);}} />}
  </>;
}

function ConsultationDialog({ api, consultation, authUser, busy, error, onClose, onEnd, onContinue }) {
  const [showPastChat,setShowPastChat]=useState(false);
  if (['ACTIVE_FREE', 'ACTIVE_PAID'].includes(consultation.status)) return <ConsultationChat api={api} consultation={consultation} authUser={authUser} busy={busy} error={error} onEnd={onEnd} />;
  if(showPastChat)return <ConsultationChat api={api} consultation={consultation} authUser={authUser} busy={busy} error={error} readOnly onEnd={onClose}/>;
  const terminal = ['COMPLETED', 'CANCELLED', 'EXPIRED', 'FAILED'].includes(consultation.status);
  return <div className="portal-backdrop"><section className="portal-dialog consult-wait-dialog" role="dialog" aria-modal="true" aria-labelledby="consult-wait-title">
    <button type="button" className="portal-close" onClick={onClose} aria-label="Close consultation"><X/></button>
    <div className="eyebrow">FACULTY CONSULTATION</div><h2 id="consult-wait-title">{terminal ? 'Consultation ended' : 'Request sent'}</h2>
    <p>{consultation.facultyName} {consultation.status === 'REQUESTED' ? 'will be notified. The free timer starts only when they accept.' : `· ${consultation.status.replaceAll('_',' ').toLowerCase()}`}</p>
    {consultation.status === 'PAYMENT_REQUIRED' && <div className="paywall"><b>Your free introductory consultation has ended.</b><p>Paid time is ₹{(consultation.ratePaise / 100).toFixed(0)} per 15 minutes. Add credits and explicitly continue to resume.</p><button type="button" className="button button-blue" onClick={onContinue} disabled={busy}>Continue for ₹{(consultation.ratePaise / 100).toFixed(0)} · 15 min</button></div>}
    {consultation.status === 'PAYMENT_REQUIRED' && <WalletRecharge api={api} />}
    {consultation.status === 'REQUESTED' && <p className="portal-note">This request is stored in the consultation queue. You can close this window and return from your consultation history.</p>}
    {error && <p className="faculty-error" role="alert">{error}</p>}
    {terminal && <><button type="button" className="button button-light" onClick={()=>setShowPastChat(true)}>View messages</button><button type="button" className="button button-blue" onClick={onClose}>Close</button></>}
  </section></div>;
}

function ConsultationHistory({history,close,open}){
  return <div className="portal-backdrop"><section className="portal-dialog consult-wait-dialog" role="dialog" aria-modal="true" aria-label="My consultations"><button type="button" className="portal-close" onClick={close} aria-label="Close history"><X/></button><div className="eyebrow">STUDENT WORKSPACE</div><h2>My consultations</h2><div className="admin-list cms-record-list">{history.map((row)=><article className="cms-record" key={row.id}><div className="cms-record-details"><b>{row.facultyName} · {row.status.replaceAll('_',' ')}</b><span>{row.topic} · {new Date(row.requestedAt).toLocaleString()}</span></div><button type="button" className="button button-light" onClick={()=>open(row)}>{row.status==='REQUESTED'?'Open request':'View'}</button></article>)}{!history.length&&<p className="cms-empty">No consultations yet.</p>}</div></section></div>;
}

function WalletRecharge({ api }) {
  const [wallet,setWallet]=useState(null); const [config,setConfig]=useState(null); const [busy,setBusy]=useState(false); const [error,setError]=useState(''); const [success,setSuccess]=useState('');
  useEffect(()=>{apiRequest(`${api}/wallet`,{credentials:'include'}).then(setWallet).catch(e=>setError(e.message));apiRequest(`${api}/payments/config`).then(setConfig).catch(e=>setError(e.message));},[api]);

  async function loadCheckout() {
    if(!window.Razorpay) await new Promise((resolve,reject)=>{const existing=document.querySelector('script[data-razorpay-checkout]');if(existing){existing.addEventListener('load',resolve,{once:true});existing.addEventListener('error',reject,{once:true});return}const script=document.createElement('script');script.src='https://checkout.razorpay.com/v1/checkout.js';script.dataset.razorpayCheckout='true';script.onload=resolve;script.onerror=reject;document.body.appendChild(script);});
  }

  async function recharge(amountPaise) {
    setBusy(true);setError('');setSuccess('');
    try {
      const order=await apiRequest(`${api}/wallet/recharge-order`,{method:'POST',credentials:'include',headers:{'Content-Type':'application/json'},body:JSON.stringify({amountPaise})});
      await loadCheckout();
      const checkout=new window.Razorpay({key:order.keyId,amount:order.amount,currency:order.currency,order_id:order.orderId,name:'Step In College',description:'Consultation credits',handler:async(response)=>{
        try {const updated=await apiRequest(`${api}/wallet/payment/verify`,{method:'POST',credentials:'include',headers:{'Content-Type':'application/json'},body:JSON.stringify({orderId:response.razorpay_order_id,paymentId:response.razorpay_payment_id,signature:response.razorpay_signature})});setWallet(updated);setSuccess('Payment verified by the server. Credits are available.');}
        catch(e){setError(`Payment submitted, but the server could not verify it: ${e.message}. Your balance was not credited.`);}
        finally {setBusy(false);}
      },modal:{ondismiss:()=>setBusy(false)}});
      checkout.on('payment.failed',(response)=>{setError(response.error?.description||'Payment was not completed. No credits were added.');setBusy(false);});
      checkout.open();
    } catch(e) {setError(e.message==='razorpay_not_configured'?'Online credit purchase is not available yet. Razorpay keys and webhook are not configured.':e.message);setBusy(false);}
  }

  return <div className="wallet-recharge"><b>Consultation wallet</b>{wallet&&<p>Available: ₹{(wallet.balancePaise/100).toFixed(2)}</p>}<div>{[100,200,300,500,1000,2000,5000].map((amount)=><button type="button" key={amount} disabled={busy||config?.configured!==true} onClick={()=>recharge(amount*100)}>Add ₹{amount}</button>)}</div>{config?.configured!==true&&<small>Payments are disabled until backend Razorpay credentials are configured.</small>}{success&&<p className="wallet-success" role="status">{success}</p>}{error&&<p className="faculty-error" role="alert">{error}</p>}</div>;
}

function ConsultationChat({ api, consultation, authUser, busy, error, onEnd, readOnly=false }) {
  const [messages, setMessages] = useState([]);
  const [body, setBody] = useState('');
  const [now, setNow] = useState(Date.now());
  const [connection, setConnection] = useState('Connecting…');
  const [typing, setTyping] = useState(false);
  const listRef = useRef(null);
  const socketRef = useRef(null);
  const deadline = consultation.status === 'ACTIVE_FREE' ? consultation.freeEndsAt : consultation.paidUntil;
  const seconds = deadline ? Math.max(0, Math.ceil((new Date(deadline).getTime() - now) / 1000)) : 0;
  const timeLabel = `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`;

  useEffect(() => {
    let alive=true;let socket=null;let retryTimer=null;
    const apiUrl = new URL(api, window.location.href);
    const wsUrl = `${apiUrl.protocol === 'https:' ? 'wss' : 'ws'}://${apiUrl.host}/api/v1/ws/consultations/${consultation.id}`;
    const loadMessages=()=>apiRequest(`${api}/consultations/${consultation.id}/messages`,{credentials:'include'}).then((rows)=>{if(alive)setMessages(rows);}).catch(()=>{});
    loadMessages();
    const clock=window.setInterval(()=>setNow(Date.now()),1000);
    if(readOnly)return()=>{alive=false;window.clearInterval(clock);};
    const connect=()=>{
      if(!alive)return;
      socket=new WebSocket(wsUrl);socketRef.current=socket;
      socket.onopen=()=>setConnection('Connected');
      socket.onclose=()=>{if(alive){setConnection('Reconnecting…');retryTimer=window.setTimeout(connect,1200);}};
      socket.onerror=()=>setConnection('Connection interrupted');
      socket.onmessage=(event)=>{
        const data=JSON.parse(event.data);
        if(data.type==='message'){
          setMessages((current)=>current.some((m)=>m.id===data.message.id||m.clientMessageId===data.message.clientMessageId)?current:[...current,data.message]);
          if(data.message.senderId!==authUser?.id&&socket?.readyState===WebSocket.OPEN)socket.send(JSON.stringify({type:'read',messageId:data.message.id}));
        }
        if(data.type==='typing')setTyping(Boolean(data.active));
        if(data.type==='read')setMessages((current)=>current.map((m)=>m.id===data.messageId?{...m,readAt:new Date().toISOString()}:m));
      };
    };
    connect();
    const refresh=window.setInterval(()=>apiRequest(`${api}/consultations/${consultation.id}`,{credentials:'include'}).then((s)=>{if(s.status==='PAYMENT_REQUIRED'||s.status==='COMPLETED')window.dispatchEvent(new CustomEvent('sic-consultation-updated',{detail:s}));}).catch(()=>{}),2500);
    return()=>{alive=false;window.clearInterval(clock);window.clearInterval(refresh);window.clearTimeout(retryTimer);socket?.close();};
  },[api,consultation.id,authUser?.id,readOnly]);

  useEffect(()=>{listRef.current?.scrollTo({top:listRef.current.scrollHeight,behavior:'smooth'});},[messages]);

  async function send(event) {
    event.preventDefault(); const value=body.trim(); if(!value)return;
    const clientMessageId=crypto.randomUUID(); setBody('');
    socketRef.current?.send(JSON.stringify({type:'message',clientMessageId,body:value}));
  }
  function sendTyping(value) { if(socketRef.current?.readyState===WebSocket.OPEN)socketRef.current.send(JSON.stringify({type:'typing',active:value})); }

  const paid = consultation.status==='ACTIVE_PAID';
  return <div className="portal-backdrop"><section className="portal-dialog consult-chat-dialog" role="dialog" aria-modal="true" aria-label="Faculty consultation chat">
    <header className="consult-chat-header"><div className="faculty-avatar"><UserRound/></div><div><b>{consultation.facultyName}</b><span>{readOnly?'Chat history':`${connection} · ₹${(consultation.ratePaise/100).toFixed(0)} / 15 min`}</span></div><div className="chat-clock"><Clock3 size={15}/>{readOnly?'Ended':paid?'Paid time':'Free time'} {readOnly?'':timeLabel}</div><button type="button" className="button button-light" disabled={busy} onClick={onEnd}>{readOnly?'Close':'End consultation'}</button></header>
    <div className="consult-chat-messages" ref={listRef} aria-live="polite">{messages.map((message)=><div key={message.id||message.clientMessageId} className={`consult-message${message.senderId===authUser?.id?' own':''}`}><p>{message.body}</p><small>{new Date(message.sentAt).toLocaleTimeString([], {hour:'2-digit',minute:'2-digit'})} {message.senderId===authUser?.id?(message.readAt?'· Read':message.deliveredAt?'· Delivered':'· Sent'):''}</small></div>)}{typing&&<small className="typing-indicator">Faculty is typing…</small>}{!messages.length&&<p className="portal-note">Your consultation is connected. Send a message to begin.</p>}</div>
    {error&&<p className="faculty-error" role="alert">{error}</p>}
    {!readOnly&&<form className="consult-chat-composer" onSubmit={send}><input value={body} maxLength={4000} onChange={(e)=>{setBody(e.target.value);sendTyping(Boolean(e.target.value));}} placeholder={connection==='Connected'?'Write a message':'Reconnecting…'} disabled={connection!=='Connected'} /><button type="submit" className="button button-blue" disabled={!body.trim()||connection!=='Connected'}><Send size={16}/> Send</button></form>}
  </section></div>;
}

function FacultyDashboard({ api, requests, busy, error, onAccept, onReload, close }) {
  const [profile,setProfile]=useState(null); const [loadError,setLoadError]=useState('');
  const [earnings,setEarnings]=useState(null); const [settlements,setSettlements]=useState([]); const [settlementBusy,setSettlementBusy]=useState(false);
  async function loadFinance(){try{const [e,s]=await Promise.all([apiRequest(`${api}/faculty/earnings`,{credentials:'include'}),apiRequest(`${api}/faculty/settlements`,{credentials:'include'})]);setEarnings(e);setSettlements(s);}catch(e){setLoadError(e.message);}}
  useEffect(()=>{apiRequest(`${api}/faculty/me`,{credentials:'include'}).then(setProfile).catch((e)=>setLoadError(e.message));loadFinance();},[api]);
  useEffect(()=>{const id=window.setInterval(onReload,5000);return()=>window.clearInterval(id);},[onReload]);
  async function requestSettlement(){setSettlementBusy(true);setLoadError('');try{await apiRequest(`${api}/faculty/settlements`,{method:'POST',credentials:'include'});await loadFinance();}catch(e){setLoadError(e.message);}finally{setSettlementBusy(false);}}
  const activeRequests=useMemo(()=>requests.filter((row)=>row.status==='REQUESTED'),[requests]);
  return <div className="portal-backdrop admin-backdrop"><section className="admin-dialog faculty-dashboard" role="dialog" aria-modal="true" aria-label="Faculty dashboard">
    <button type="button" className="portal-close" onClick={close} aria-label="Close faculty dashboard"><X/></button><div className="eyebrow">FACULTY WORKSPACE</div><h2>{profile?.name ? `Welcome, ${profile.name}` : 'Faculty dashboard'}</h2>
    {profile&&<div className="faculty-dashboard-profile"><b>{profile.verificationStatus}</b><span>Rate: ₹{(profile.consultationRatePaise/100).toFixed(0)} per 15 minutes</span><span>{profile.availabilityStatus}</span><span>{profile.department} · {profile.institutionName}</span></div>}
    {earnings&&<div className="faculty-dashboard-profile"><b>Earnings</b><span>Gross ₹{(earnings.grossPaise/100).toFixed(2)}</span><span>Platform commission ₹{(earnings.commissionPaise/100).toFixed(2)}</span><span>Your net ₹{(earnings.netPaise/100).toFixed(2)}</span><span>Available ₹{(earnings.availablePaise/100).toFixed(2)}</span><span>In review ₹{(earnings.requestedPaise/100).toFixed(2)}</span><span>Paid ₹{(earnings.paidPaise/100).toFixed(2)}</span><button type="button" className="button button-blue" disabled={settlementBusy||earnings.availablePaise<1} onClick={requestSettlement}>Request available settlement</button></div>}
    {settlements.length>0&&<div className="admin-list cms-record-list"><h3>Settlement history</h3>{settlements.map((s)=><article className="cms-record" key={s.id}><div className="cms-record-details"><b>₹{(s.amountPaise/100).toFixed(2)} · {s.status}</b><span>{new Date(s.requestedAt).toLocaleString()}{s.paymentReference?` · ${s.paymentReference}`:''}</span></div></article>)}</div>}
    {(loadError||error)&&<p className="faculty-error" role="alert">{loadError||error}</p>}
    <div className="cms-list-heading"><h3>Consultation requests</h3><button type="button" className="button button-light" onClick={onReload}>Refresh</button></div>
    <div className="admin-list cms-record-list">{activeRequests.map((request)=><article className="cms-record" key={request.id}><div className="cms-record-details"><b>{request.studentName}</b><span>{request.topic} · requested {new Date(request.requestedAt).toLocaleString()}</span></div><button type="button" className="button button-blue" disabled={busy} onClick={()=>onAccept(request.id)}>Accept · start free trial</button></article>)}{!activeRequests.length&&<p className="cms-empty">No waiting requests.</p>}</div>
  </section></div>;
}
