import { useEffect, useRef, useState } from 'react'
import Icon from './Icon'

function ShopInteractions() {
  const [cartOpen, setCartOpen] = useState(false)
  const [chatOpen, setChatOpen] = useState(false)
  const [message, setMessage] = useState('')
  const [messages, setMessages] = useState([{ text: 'Xin chào! Torano có thể giúp gì cho bạn?', from: 'bot' }])
  const chatBodyRef = useRef(null)

  useEffect(() => {
    const openCart = () => setCartOpen(true)
    window.addEventListener('torano:open-cart', openCart)
    return () => window.removeEventListener('torano:open-cart', openCart)
  }, [])

  useEffect(() => {
    if (chatBodyRef.current) chatBodyRef.current.scrollTop = chatBodyRef.current.scrollHeight
  }, [messages, chatOpen])

  const sendMessage = (event) => {
    event.preventDefault()
    const text = message.trim()
    if (!text) return
    setMessages((current) => [...current, { text, from: 'me' }])
    setMessage('')
    window.setTimeout(() => setMessages((current) => [...current, { text: 'Cảm ơn bạn! Chatbot sẽ trả lời tại đây khi được kết nối.', from: 'bot' }]), 500)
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
    <section className={`chat${chatOpen ? ' on' : ''}`} aria-label="Trợ lý TORANO">
      <div className="chat-h"><div>Trợ lý TORANO<small>Thường trả lời ngay</small></div><button onClick={() => setChatOpen(false)} aria-label="Đóng chatbot"><Icon name="close"/></button></div>
      <div className="chat-b" ref={chatBodyRef}>{messages.map((item, index) => <div className={`msg${item.from === 'me' ? ' me' : ''}`} key={`${index}-${item.from}`}>{item.text}</div>)}</div>
      <form className="chat-f" onSubmit={sendMessage}><input value={message} onChange={(event) => setMessage(event.target.value)} placeholder="Nhập tin nhắn..." autoComplete="off"/><button type="submit" aria-label="Gửi">➤</button></form>
    </section>
    <div className="float"><button className="chat-fab" onClick={() => setChatOpen((open) => !open)} aria-label="Mở chatbot">◌</button><button className="up" onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })} aria-label="Lên đầu trang"><Icon name="arrow"/></button></div>
  </>
}

export default ShopInteractions
