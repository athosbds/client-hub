export type TicketStatus = 'ACTIVE' | 'PAID' | 'EXITED'
export type PaymentMethod = 'PIX' | 'CARD' | 'FREE'

export interface Ticket {
  id: number
  identifier: string
  plate: string
  location: string
  entryTime: string
  status: TicketStatus
}

export interface Quote {
  identifier: string
  plate: string
  elapsedMinutes: number
  status: TicketStatus
  totalAmount: number
  paidAmount: number
  dueAmount: number
}

export interface PaymentReceipt {
  transactionId: number
  identifier: string
  method: PaymentMethod
  amount: number
  paymentDeadline: string
  secondsRemaining: number
}

export interface ExitValidation {
  allowed: boolean
  reason: string
  message: string
  quote: Quote | null
}
