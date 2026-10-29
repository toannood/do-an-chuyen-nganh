import { useState } from 'react'
import Icon from './Icon'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import AuthPage from '../features/auth/AuthPage'

const navigation = [
  { label: 'SẢN PHẨM MỚI' },
  { label: 'DANH MỤC SALE', sale: true },
  { label: 'ÁO NAM', categories: ['Áo Polo', 'Áo Thun', 'Áo Sơ Mi', 'Áo - Quần Nỉ', 'Áo Blazer', 'Áo Len', 'Áo Khoác'] },
  { label: 'QUẦN NAM', categories: ['Quần Short', 'Quần Dài Kaki', 'Quần Jeans', 'Quần Âu', 'Quần Gió'] },
  { label: 'PHỤ KIỆN', categories: ['Thắt lưng'] },
  { label: 'TIN TỨC' },
]

function Header() {
  const { isAuthenticated } = useAuth()
  const { showToast } = useToast()
  const [menuOpen, setMenuOpen] = useState(false)
  const [authOpen, setAuthOpen] = useState(false)
  const [search, setSearch] = useState('')

  const unavailable = (label) => showToast(`${label}: Chức năng chưa sẵn sàng`)
  const accountLabel = 'Tài khoản'
  const openAccount = () => {
    if (isAuthenticated) {
      setAuthOpen(true)
      return
    }
    window.history.pushState({}, '', '/dang-nhap')
    window.dispatchEvent(new PopStateEvent('popstate'))
  }

  return (
    <>
      <div className="announce"><div className="marquee">{Array.from({ length: 4 }, (_, i) => <span key={i}>🚚 Freeship mọi đơn hàng　 •　 🔥 Voucher lớn - Sale giá độc quyền　 •　 🔥 Đổi trả hàng trong 7 ngày　 •　</span>)}</div></div>
      <header className="header">
        <div className="top"><div className="inner">
          <button className="burger" onClick={() => setMenuOpen(true)} aria-label="Mở danh mục"><Icon name="menu"/></button>
          <a className="logo" href="/" onClick={(event) => { event.preventDefault(); if (window.location.pathname !== '/') { window.history.pushState({}, '', '/'); window.dispatchEvent(new PopStateEvent('popstate')) } window.scrollTo({ top: 0, behavior: 'smooth' }) }}>TORANO</a>
          <form className="search" onSubmit={(event) => { event.preventDefault(); unavailable('Tìm kiếm') }}><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Bạn đang tìm gì..." aria-label="Tìm kiếm sản phẩm"/><button type="submit" aria-label="Tìm kiếm"><Icon name="search"/></button></form>
          <div className="actions">
            <button className="hide-m" onClick={() => unavailable('Cửa hàng')}><Icon name="store"/>Cửa hàng</button>
            <button className="hide-m" onClick={openAccount}><Icon name="user"/>{accountLabel}</button>
            <button onClick={() => window.dispatchEvent(new Event('torano:open-cart'))}><span className="cart-n"><Icon name="bag"/><b>0</b></span>Giỏ hàng</button>
          </div>
        </div></div>
        <nav className="nav-row" aria-label="Danh mục chính"><ul className="nav">
          {navigation.map((item) => <li key={item.label} className={`${item.sale ? 'sale ' : ''}${item.categories ? 'has-mega' : ''}`} onClick={() => !item.categories && unavailable(item.label)}>{item.label}{item.sale && <span className="tag">−50%</span>}{item.categories && <><Icon name="chevron"/><div className="mega"><ul>{item.categories.map((category) => <li key={category} onClick={(event) => { event.stopPropagation(); unavailable(category) }}><div className="ph"/><span>{category}</span></li>)}</ul></div></>}</li>)}
        </ul></nav>
      </header>
      {menuOpen && <><button className="overlay on" aria-label="Đóng danh mục" onClick={() => setMenuOpen(false)}/><aside className="panel left on"><div className="panel-head">DANH MỤC <button onClick={() => setMenuOpen(false)} aria-label="Đóng"><Icon name="close"/></button></div><ul className="dm">{navigation.map((item) => <li key={item.label}><button onClick={() => unavailable(item.label)}>{item.label}</button>{item.categories?.map((category) => <button className="dm-sub" key={category} onClick={() => unavailable(category)}>— {category}</button>)}</li>)}</ul></aside></>}
      {authOpen && <AuthPage onClose={() => setAuthOpen(false)} onSuccess={() => setAuthOpen(false)}/>}
    </>
  )
}

export default Header
