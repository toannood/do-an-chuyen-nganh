import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react'
import ToastNotification from '../components/ToastNotification'

const ToastContext = createContext(null)

function detectToastType(msg, explicitType) {
  if (explicitType) return explicitType
  const lower = (msg || '').toLowerCase()
  if (
    lower.includes('lỗi') ||
    lower.includes('thất bại') ||
    lower.includes('không thể') ||
    lower.includes('sai')
  ) {
    return 'error'
  }
  if (
    lower.includes('không hợp lệ') ||
    lower.includes('không đủ') ||
    lower.includes('không có') ||
    lower.includes('tối đa') ||
    lower.includes('tối thiểu') ||
    lower.includes('chỉ còn') ||
    lower.includes('vượt quá') ||
    lower.includes('hết hàng') ||
    lower.includes('hết hạn') ||
    lower.includes('hết lượt') ||
    lower.includes('vui lòng') ||
    lower.includes('chưa') ||
    lower.includes('phải gồm') ||
    lower.includes('phải đúng')
  ) {
    return 'warning'
  }
  if (
    lower.includes('thành công') ||
    lower.includes('đã thêm') ||
    lower.includes('đã xóa') ||
    lower.includes('đã cập nhật') ||
    lower.includes('đã lưu') ||
    lower.includes('đã duyệt') ||
    lower.includes('đã hủy') ||
    lower.includes('đã tự động') ||
    lower.includes('áp dụng')
  ) {
    return 'success'
  }
  return 'info'
}

export function ToastProvider({ children }) {
  const [toast, setToast] = useState(null)
  const timerRef = useRef(null)

  const hideToast = useCallback(() => {
    window.clearTimeout(timerRef.current)
    setToast(null)
  }, [])

  const showToast = useCallback((nextMessage = 'Chức năng chưa sẵn sàng', explicitType = null) => {
    window.clearTimeout(timerRef.current)
    const type = detectToastType(nextMessage, explicitType)
    setToast({ id: Date.now(), message: nextMessage, type })
    const duration = nextMessage.length > 50 ? 5000 : 4200
    timerRef.current = window.setTimeout(() => setToast(null), duration)
  }, [])

  useEffect(() => () => window.clearTimeout(timerRef.current), [])

  const value = useMemo(() => ({ showToast, hideToast }), [showToast, hideToast])

  return (
    <ToastContext.Provider value={value}>
      {children}
      <ToastNotification toast={toast} onClose={hideToast} autoHideMs={0} />
    </ToastContext.Provider>
  )
}

export function useToast() {
  const context = useContext(ToastContext)
  if (!context) throw new Error('useToast phải được dùng bên trong ToastProvider')
  return context
}
