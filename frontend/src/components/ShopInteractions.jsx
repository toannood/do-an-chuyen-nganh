import { useEffect, useRef, useState } from 'react'
import Icon from './Icon'
import ClientLink from './ClientLink'
import { chatbotApi } from '../features/chatbot/chatbotApi'
import { useAuth } from '../context/AuthContext'

const GREETING = { text: 'Xin chào! Torano có thể giúp gì cho bạn?', from: 'bot' }
const CHAT_SUGGESTIONS = [
  'Tư vấn áo polo đang bán',
  'Gợi ý phối đồ đi làm',
  'Torano đang có khuyến mãi nào?',
  'Cách theo dõi đơn hàng',
]
const MAX_MESSAGE_LENGTH = 500
const PRODUCT_LINK_PATTERN = /(\/san-pham\/\d+)/g

function renderMessageText(text) {
  return String(text).split(PRODUCT_LINK_PATTERN).map((part, index) => (
    /^\/san-pham\/\d+$/.test(part)
      ? <ClientLink className="chat-product-link" href={part} key={`${part}-${index}`}>Xem sản phẩm ↗</ClientLink>
      : part
  ))
}

function ShopInteractions() {
  const { logout } = useAuth()
  const [cartOpen, setCartOpen] = useState(false)
  const [chatOpen, setChatOpen] = useState(false)
  const [message, setMessage] = useState('')
  const [messages, setMessages] = useState([GREETING])
  const [sending, setSending] = useState(false)
  const chatBodyRef = useRef(null)
  const conversationRef = useRef(0)

  useEffect(() => {
    const openCart = () => setCartOpen(true)
    window.addEventListener('torano:open-cart', openCart)
    return () => window.removeEventListener('torano:open-cart', openCart)
  }, [])

  useEffect(() => {
    if (chatBodyRef.current) chatBodyRef.current.scrollTop = chatBodyRef.current.scrollHeight
  }, [messages, chatOpen])

  const sendMessage = async (event, suggestedMessage) => {
    event?.preventDefault()
    if (sending) return
    const text = (suggestedMessage ?? message).trim()
    if (!text || text.length > MAX_MESSAGE_LENGTH) return
    const history = messages
      .filter((item) => item.from === 'me' || item.from === 'bot')
      .slice(-8)
      .map((item) => ({ role: item.from === 'me' ? 'user' : 'assistant', content: item.text }))
    setMessages((current) => [...current, { text, from: 'me' }])
    setMessage('')
    setSending(true)
    const conversation = conversationRef.current
    try {
      const response = await chatbotApi.sendMessage(text, history)
      if (conversation !== conversationRef.current) return
      if (response.data?.loginRequired) logout()
      setMessages((current) => [...current, {
        text: response.data?.message || 'Chatbot đang bận, vui lòng thử lại sau.',
        from: 'bot',
        loginRequired: Boolean(response.data?.loginRequired),
        contactUrl: response.data?.contactUrl,
      }])
    } catch {
      if (conversation !== conversationRef.current) return
      setMessages((current) => [...current, {
        text: 'Chatbot đang bận, vui lòng thử lại sau. Bạn có thể liên hệ Torano tại trang Liên hệ.',
        from: 'bot',
        contactUrl: 'mailto:cskh@torano.vn',
      }])
    } finally {
      if (conversation === conversationRef.current) setSending(false)
    }
  }

  const closeChat = () => {
    conversationRef.current += 1
    setChatOpen(false)
    setMessages([GREETING])
    setMessage('')
    setSending(false)
  }

  const goToLogin = () => {
    closeChat()
    window.history.pushState({}, '', '/dang-nhap')
    window.dispatchEvent(new PopStateEvent('popstate'))
  }

  const closePanels = () => setCartOpen(false)

  const goToCartPage = () => {
    closePanels()
    window.history.pushState({}, '', '/gio-hang')
    window.dispatchEvent(new PopStateEvent('popstate'))
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  return <>
    {cartOpen && <><button className="overlay on" aria-label="Đóng giỏ hàng" onClick={closePanels}/><aside className="panel right on"><div className="panel-head">GIỎ HÀNG <button onClick={closePanels} aria-label="Đóng"><Icon name="close"/></button></div><p style={{ padding: '20px 0', textAlign: 'center', color: '#656565' }}>Quản lý các sản phẩm trong túi đồ của bạn.</p><button className="btn" onClick={goToCartPage}>Xem giỏ hàng & Thanh toán</button></aside></>}
    <section className={`chat${chatOpen ? ' on' : ''}`} aria-label="Trợ lý TORANO" aria-hidden={!chatOpen}>
      <div className="chat-h"><div>Trợ lý TORANO<small>Thường trả lời ngay</small></div><button type="button" onClick={closeChat} aria-label="Đóng chatbot"><Icon name="close"/></button></div>
      <div className="chat-b" ref={chatBodyRef} aria-live="polite">
        {messages.map((item, index) => <div className="chat-message-wrap" key={`${index}-${item.from}`}>
          <div className={`msg${item.from === 'me' ? ' me' : ''}`}>{renderMessageText(item.text)}</div>
          {item.loginRequired && <button type="button" className="chat-login-link" onClick={goToLogin}>Đăng nhập để tra cứu đơn hàng</button>}
          {item.contactUrl && <a className="chat-contact-link" href={item.contactUrl}>Liên hệ Torano</a>}
        </div>)}
        {messages.length === 1 && <div className="chat-suggestions" aria-label="Câu hỏi gợi ý">
          {CHAT_SUGGESTIONS.map((suggestion) => <button type="button" key={suggestion} onClick={(event) => sendMessage(event, suggestion)} disabled={sending}>{suggestion}</button>)}
        </div>}
        {sending && <div className="msg chat-typing" role="status">Torano đang trả lời…</div>}
      </div>
      <form className="chat-f" onSubmit={sendMessage}>
        <input value={message} onChange={(event) => setMessage(event.target.value)} placeholder="Nhập tin nhắn..." autoComplete="off" maxLength={MAX_MESSAGE_LENGTH} aria-label="Tin nhắn" disabled={sending}/>
        <button type="submit" aria-label="Gửi" disabled={sending || !message.trim()}>➤</button>
      </form>
    </section>
    <div className="float"><button className="chat-fab" onClick={() => chatOpen ? closeChat() : setChatOpen(true)} aria-label={chatOpen ? 'Đóng chatbot' : 'Mở chatbot'} aria-expanded={chatOpen}>◌</button><button className="up" onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })} aria-label="Lên đầu trang"><Icon name="arrow"/></button></div>
  </>
}

export default ShopInteractions
