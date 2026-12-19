import { useEffect } from 'react'
import './ToastNotification.css'

function resolveDefaultLabel(type) {
  switch (type) {
    case 'error':
      return 'THÔNG BÁO LỖI'
    case 'warning':
      return 'LƯU Ý'
    case 'success':
      return 'THÀNH CÔNG'
    default:
      return 'THÔNG BÁO'
  }
}

function ToastNotification({ toast, onClose, autoHideMs = 4000 }) {
  useEffect(() => {
    if (!toast || !toast.message || autoHideMs <= 0) return undefined
    const timer = window.setTimeout(() => {
      onClose()
    }, autoHideMs)
    return () => window.clearTimeout(timer)
  }, [toast, onClose, autoHideMs])

  if (!toast || !toast.message) return null

  const label = toast.title || resolveDefaultLabel(toast.type)

  return (
    <div
      key={toast.id || toast.message}
      className="owen-toast"
      role="status"
      aria-live="polite"
    >
      <div className="owen-toast-content">
        <span className="owen-toast-label">{label}</span>
        <p className="owen-toast-text">{toast.message}</p>
      </div>
      <button
        type="button"
        className="owen-toast-close"
        onClick={onClose}
        aria-label="Đóng thông báo"
      >
        ×
      </button>
    </div>
  )
}

export default ToastNotification
