import type { ExitValidation, PaymentMethod, PaymentReceipt, Quote, Ticket } from '../types/parking'

const apiUrl = (import.meta.env.VITE_API_URL ?? '').replace(/\/$/, '')

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${apiUrl}${path}`, {
    ...init,
    headers: { 'Content-Type': 'application/json', ...init?.headers },
  })
  if (!response.ok) {
    let message = `Não foi possível concluir a solicitação (${response.status}).`
    try {
      const problem = await response.json() as { detail?: string; title?: string }
      message = problem.detail ?? problem.title ?? message
    } catch { /* keeps the status based message */ }
    throw new Error(message)
  }
  return response.json() as Promise<T>
}

export const parkingApi = {
  checkIn: (plate: string, location: string) => request<Ticket>('/api/v1/tickets/check-in', {
    method: 'POST', body: JSON.stringify({ plate: plate.toUpperCase().replace(/\s/g, ''), location }),
  }),
  quote: (identifier: string) => request<Quote>(`/api/v1/tickets/${encodeURIComponent(identifier)}/quote`),
  pay: (identifier: string, method: PaymentMethod) => request<PaymentReceipt>(`/api/v1/tickets/${encodeURIComponent(identifier)}/pay`, {
    method: 'POST', body: JSON.stringify({ method }),
  }),
  validateExit: (identifier: string) => request<ExitValidation>(`/api/v1/tickets/${encodeURIComponent(identifier)}/validate-exit`, {
    method: 'POST',
  }),
}
