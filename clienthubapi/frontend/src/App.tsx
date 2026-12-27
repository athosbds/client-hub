import { useEffect, useState, type FormEvent } from 'react'
import { parkingApi } from './services/parkingApi'
import type { ExitValidation, PaymentMethod, PaymentReceipt, Quote } from './types/parking'

type Stage = 'lookup' | 'quote' | 'checkout' | 'receipt' | 'exit'

const money = (amount: number) => new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(amount)
const timeLeft = (seconds: number) => `${String(Math.floor(seconds / 60)).padStart(2, '0')}:${String(seconds % 60).padStart(2, '0')}`

function App() {
  const [stage, setStage] = useState<Stage>('lookup')
  const [identifier, setIdentifier] = useState('')
  const [plate, setPlate] = useState('')
  const [location, setLocation] = useState('Estacionamento Central')
  const [quote, setQuote] = useState<Quote | null>(null)
  const [receipt, setReceipt] = useState<PaymentReceipt | null>(null)
  const [receiptReceivedAt, setReceiptReceivedAt] = useState<number | null>(null)
  const [exitResult, setExitResult] = useState<ExitValidation | null>(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [now, setNow] = useState(Date.now())

  useEffect(() => {
    const timer = window.setInterval(() => setNow(Date.now()), 1000)
    return () => window.clearInterval(timer)
  }, [])

  const secondsRemaining = receipt && receiptReceivedAt !== null
    ? Math.max(0, receipt.secondsRemaining - Math.floor((now - receiptReceivedAt) / 1000))
    : 0

  async function run<T>(action: () => Promise<T>, onSuccess: (value: T) => void) {
    setBusy(true)
    setError('')
    try { onSuccess(await action()) }
    catch (cause) { setError(cause instanceof Error ? cause.message : 'Ocorreu um erro inesperado.') }
    finally { setBusy(false) }
  }

  function lookup(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const value = identifier.trim()
    if (!value) return
    void run(() => parkingApi.quote(value), (result) => { setQuote(result); setStage('quote') })
  }

  function checkIn(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    void run(async () => {
      const ticket = await parkingApi.checkIn(plate, location)
      return { ticket, quote: await parkingApi.quote(ticket.identifier) }
    }, ({ ticket, quote: result }) => {
      setIdentifier(ticket.identifier)
      setQuote(result)
      setStage('quote')
    })
  }

  function pay(method: PaymentMethod) {
    if (!quote) return
    void run(async () => {
      const result = await parkingApi.pay(quote.identifier, method)
      const receivedAt = Date.now()
      return { receipt: result, quote: await parkingApi.quote(result.identifier), receivedAt }
    }, ({ receipt: result, quote: updatedQuote, receivedAt }) => {
      setReceipt(result)
      setReceiptReceivedAt(receivedAt)
      setQuote(updatedQuote)
      setStage('receipt')
    })
  }

  function validateExit() {
    if (!quote) return
    void run(() => parkingApi.validateExit(quote.identifier), (result) => {
      setExitResult(result)
      if (result.quote) setQuote(result.quote)
      setStage('exit')
    })
  }

  const backToStart = () => {
    setStage('lookup')
    setQuote(null)
    setReceipt(null)
    setReceiptReceivedAt(null)
    setExitResult(null)
    setError('')
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#inicio" onClick={(event) => { event.preventDefault(); backToStart() }} aria-label="ParkPass, início">
          <span className="brand-mark" aria-hidden="true"><span /></span>
          <span>park<span className="brand-light">pass</span></span>
        </a>
        <div className="topbar-right"><span className="secure-dot" /> pagamento seguro <span className="topbar-divider" /> <span className="help-link">Precisa de ajuda?</span></div>
      </header>

      <main className="main-wrap">
        <section className="intro-row">
          <div>
            <div className="eyebrow"><span className="eyebrow-line" /> ESTACIONE. RESOLVA. SIGA.</div>
            <h1>Sua saída começa <em>por aqui.</em></h1>
            <p className="intro-copy">Consulte seu ticket, confira o valor e deixe tudo pronto antes de chegar à cancela.</p>
          </div>
          <div className="hero-art" aria-hidden="true">
            <div className="sun" /><div className="art-hill hill-back" /><div className="art-hill hill-front" />
            <div className="road"><span /><span /><span /></div><div className="art-pin">P</div>
          </div>
        </section>

        <section className="workspace" aria-live="polite">
          <div className="workspace-head">
            <div className="step-track">
              <span className={stage === 'lookup' ? 'step active' : 'step done'}><b>01</b> localizar</span><i />
              <span className={['quote', 'checkout', 'receipt', 'exit'].includes(stage) ? 'step active' : 'step'}><b>02</b> conferir</span><i />
              <span className={['receipt', 'exit'].includes(stage) ? 'step active' : 'step'}><b>03</b> liberar saída</span>
            </div>
            <span className="online-indicator"><span /> sistema online</span>
          </div>

          {stage === 'lookup' && (
            <div className="lookup-layout">
              <div className="lookup-main">
                <div className="section-kicker">BEM-VINDO AO PARKPASS</div>
                <h2>Encontre seu ticket</h2>
                <p className="muted">Digite o código do ticket ou a placa do veículo para ver sua permanência.</p>
                <form className="lookup-form" onSubmit={lookup}>
                  <label htmlFor="identifier">Código do ticket ou placa</label>
                  <div className="input-combo"><span className="search-icon" aria-hidden="true" /><input id="identifier" value={identifier} onChange={(event) => setIdentifier(event.target.value.toUpperCase())} placeholder="Ex.: PKP-A1B2C3 ou BRA2E19" autoComplete="off" /><button className="primary-button" disabled={busy || !identifier.trim()}>{busy ? 'Buscando…' : 'Consultar'} <span aria-hidden="true">→</span></button></div>
                  <div className="form-hint"><span className="info-icon">i</span> Você encontra o código no ticket recebido na entrada.</div>
                </form>
                <div className="or-divider"><span /> ou <span /></div>
                <button className="text-button" onClick={() => { setError(''); setStage('quote'); setQuote(null) }}>Vai estacionar agora? <b>Registrar entrada</b> <span>↗</span></button>
              </div>
              <aside className="side-note">
                <div className="note-icon">✳</div>
                <div className="section-kicker">SEM FILA, SEM SURPRESA</div>
                <h3>Resolva antes de chegar à cancela.</h3>
                <p>Confira o valor atualizado e pague direto pelo celular. Você tem 15 minutos após o pagamento para sair.</p>
                <div className="note-foot"><span className="note-check">✓</span> Simples do começo ao fim</div>
              </aside>
            </div>
          )}

          {stage === 'quote' && !quote && (
            <div className="checkin-layout">
              <div className="back-row"><button className="back-button" onClick={backToStart}>← Voltar</button><span className="section-kicker">NOVA ENTRADA</span></div>
              <h2>Registrar veículo</h2>
              <p className="muted">Crie um ticket para simular a entrada no estacionamento.</p>
              <form className="checkin-form" onSubmit={checkIn}>
                <label htmlFor="plate">Placa Mercosul</label><input id="plate" value={plate} onChange={(event) => setPlate(event.target.value.toUpperCase().replace(/\s/g, ''))} placeholder="BRA2E19" maxLength={7} required />
                <label htmlFor="location">Local do estacionamento</label><input id="location" value={location} onChange={(event) => setLocation(event.target.value)} required />
                <button className="primary-button" disabled={busy || !plate || !location}>{busy ? 'Registrando…' : 'Criar ticket'} <span>→</span></button>
              </form>
            </div>
          )}

          {stage === 'quote' && quote && (
            <div className="quote-layout">
              <div className="back-row"><button className="back-button" onClick={backToStart}>← Nova consulta</button><span className={`status-pill ${quote.status.toLowerCase()}`}><span />{quote.status === 'PAID' ? 'Pagamento registrado' : quote.status === 'EXITED' ? 'Saída realizada' : 'Ticket ativo'}</span></div>
              <div className="quote-heading"><div><div className="section-kicker">RESUMO DA PERMANÊNCIA</div><h2>Seu ticket está pronto.</h2></div><div className="ticket-code"><span>CÓDIGO DO TICKET</span><strong>{quote.identifier}</strong></div></div>
              <div className="vehicle-strip"><div className="vehicle-icon">▰</div><div><span>VEÍCULO</span><strong>{quote.plate}</strong></div><div className="strip-divider" /><div><span>TEMPO ESTACIONADO</span><strong>{quote.elapsedMinutes} <small>min</small></strong></div><div className="strip-divider" /><div><span>STATUS</span><strong>{quote.status === 'EXITED' ? 'Finalizado' : quote.status === 'PAID' ? 'Pago' : 'Em aberto'}</strong></div></div>
              <div className="amount-grid"><div><span>Valor da permanência</span><strong>{money(quote.totalAmount)}</strong></div><div><span>Já pago</span><strong>{money(quote.paidAmount)}</strong></div><div className="amount-due"><span>Saldo para sair</span><strong>{money(quote.dueAmount)}</strong></div></div>
              <div className="quote-footer"><div className="rate-note"><span>◷</span><div><b>Tarifa calculada em tempo real</b><small>R$ 3 por fração de 30 minutos</small></div></div><button className="primary-button" onClick={() => setStage('checkout')} disabled={quote.status === 'EXITED'}>{quote.dueAmount > 0 ? 'Continuar para pagamento' : 'Validar saída'} <span>→</span></button></div>
            </div>
          )}

          {stage === 'checkout' && quote && (
            <div className="checkout-layout">
              <div className="back-row"><button className="back-button" onClick={() => setStage('quote')}>← Voltar ao resumo</button><span className="section-kicker">PAGAMENTO</span></div>
              <h2>Como deseja pagar?</h2><p className="muted">O valor será registrado neste ticket e sua janela de saída começa em seguida.</p>
              <div className="checkout-summary"><div><span>Ticket {quote.identifier}</span><b>{quote.plate}</b></div><strong>{money(quote.dueAmount)}</strong></div>
              <div className="payment-options">
                {quote.dueAmount > 0 ? <>
                  <button className="payment-option" disabled={busy} onClick={() => pay('PIX')}><span className="pay-icon pix-icon">◇</span><span><b>Pix</b><small>Registro de pagamento de demonstração</small></span><span className="option-arrow">→</span></button>
                  <button className="payment-option" disabled={busy} onClick={() => pay('CARD')}><span className="pay-icon card-icon">▭</span><span><b>Cartão de crédito</b><small>Pagamento de demonstração</small></span><span className="option-arrow">→</span></button>
                </> : <button className="payment-option" disabled={busy} onClick={() => pay('FREE')}><span className="pay-icon free-icon">✓</span><span><b>Validar gratuidade</b><small>Sem valor pendente para este ticket</small></span><span className="option-arrow">→</span></button>}
              </div>
              {busy && <div className="inline-loading"><span className="spinner" /> Registrando pagamento…</div>}
              <div className="secure-note"><span>♢</span> Seus dados são tratados com segurança. Nenhum dado de cartão é armazenado nesta demonstração.</div>
            </div>
          )}

          {stage === 'receipt' && receipt && quote && (
            <div className="receipt-layout">
              <div className="receipt-success"><span className="success-check">✓</span><div className="section-kicker">PAGAMENTO CONFIRMADO</div><h2>Pronto. Pode seguir.</h2><p>Seu pagamento foi registrado. Agora é só chegar à cancela dentro do prazo.</p></div>
              <div className="receipt-card"><div><span>VALOR REGISTRADO</span><strong>{money(receipt.amount)}</strong></div><div><span>MÉTODO</span><strong>{receipt.method === 'PIX' ? 'Pix' : receipt.method === 'CARD' ? 'Cartão' : 'Gratuidade'}</strong></div><div><span>COMPROVANTE</span><strong>#{receipt.transactionId}</strong></div></div>
              <div className={`countdown-card ${secondsRemaining === 0 ? 'expired' : ''}`}><div className="countdown-copy"><span className="section-kicker">TEMPO PARA SAIR</span><p>{secondsRemaining > 0 ? 'Sua janela está aberta. Dirija-se à saída.' : 'Sua janela encerrou. Consulte o saldo atualizado.'}</p></div><strong className="countdown">{timeLeft(secondsRemaining)}</strong></div>
              <button className="primary-button full-button" onClick={validateExit} disabled={busy}>{busy ? 'Consultando cancela…' : 'Simular validação na cancela'} <span>→</span></button>
            </div>
          )}

          {stage === 'exit' && exitResult && (
            <div className="exit-layout">
              <div className={`gate-symbol ${exitResult.allowed ? 'gate-open' : 'gate-hold'}`}>{exitResult.allowed ? '✓' : '!'}</div>
              <div className="section-kicker">VALIDAÇÃO DA CANCELA</div>
              <h2>{exitResult.allowed ? 'Saída autorizada.' : exitResult.reason === 'expired' ? 'Prazo de saída encerrado.' : exitResult.reason === 'already_exited' ? 'Ticket já finalizado.' : 'Ainda há um passo.'}</h2>
              <p className="exit-message">{exitResult.message}</p>
              {exitResult.quote && <div className="exit-balance"><span>Saldo atualizado</span><strong>{money(exitResult.quote.dueAmount)}</strong></div>}
              {!exitResult.allowed && exitResult.quote && exitResult.quote.dueAmount > 0 && <button className="primary-button full-button" onClick={() => { setQuote(exitResult.quote); setStage('checkout') }}>Pagar saldo residual <span>→</span></button>}
              <button className="text-button exit-home" onClick={backToStart}>Voltar ao início <span>↗</span></button>
            </div>
          )}

          {error && <div className="error-banner" role="alert"><span>!</span><div><b>Não foi possível continuar</b><p>{error}</p></div><button aria-label="Fechar aviso" onClick={() => setError('')}>×</button></div>}
        </section>

        <section className="trust-row"><div><span className="trust-mark">✓</span> Tarifas transparentes</div><div><span className="trust-mark">⌁</span> Pagamento pelo celular</div><div><span className="trust-mark">◷</span> 15 minutos para sair</div></section>
      </main>
      <footer className="footer"><span>© 2026 ParkPass</span><span>Mobilidade simples, do seu jeito.</span><span>Feito para seguir viagem <b>↗</b></span></footer>
    </div>
  )
}

export default App
