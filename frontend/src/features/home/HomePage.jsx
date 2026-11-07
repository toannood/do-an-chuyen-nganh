import Icon from '../../components/Icon'
import ClientLink from '../../components/ClientLink'
import ProductCard from '../../components/ProductCard'
import { useEffect, useRef, useState } from 'react'
import { useToast } from '../../context/ToastContext'
import { banners, categories, homeProductSections, looks, products, services, technologies, vouchers } from '../../data/homeMockData'

function Banner({ item, className = '' }) {
  const { showToast } = useToast()
  return <a className={`ph ${className}`} href={`#${item.key}`} data-banner={item.key} onClick={(event) => { event.preventDefault(); showToast(`${item.label}: Chức năng chưa sẵn sàng`) }} aria-label={item.label}/>
}

function VoucherSection() {
  const { showToast } = useToast()
  return <section className="voucher-section"><div className="sec-head"><h2>Độc quyền trên website</h2></div><div className="vouchers" id="vouchers">{vouchers.map((voucher) => <article className="voucher" key={voucher.id}><small>★ Độc quyền trên website</small><div className="code">{voucher.code}</div><div className="off">Giảm 000.000₫</div><div className="cond">Áp dụng cho đơn hàng từ 000.000₫<br/>HSD dd/mm/yyyy · còn 00 lượt</div><button className="btn" onClick={() => showToast('Lưu mã: Chức năng chưa sẵn sàng')}>Lưu mã</button></article>)}</div></section>
}

function ProductSection({ section }) {
  const { showToast } = useToast()
  const banner = banners.find((item) => item.key === section.banner)
  return <section><Banner item={banner} className="banner"/><div className="grid c4" data-key={section.key}>{products.map((product) => <ProductCard product={product} key={`${section.key}-${product.id}`}/>)}</div><div className="more"><button className="btn" onClick={() => showToast(`${section.action.replace(' »', '')}: Chức năng chưa sẵn sàng`)}>{section.action}</button></div></section>
}

function CategorySection({ category }) {
  const { showToast } = useToast()
  const productsInCategory = products.slice(0, 6)
  const cloneCount = Math.min(3, productsInCategory.length)
  const loopProducts = [
    ...productsInCategory.slice(-cloneCount).map((product) => ({ ...product, loopClone: 'before' })),
    ...productsInCategory,
    ...productsInCategory.slice(0, cloneCount).map((product) => ({ ...product, loopClone: 'after' })),
  ]
  const viewportRef = useRef(null)
  const dragStartRef = useRef(null)
  const movingRef = useRef(false)
  const [viewportWidth, setViewportWidth] = useState(0)
  const [position, setPosition] = useState(cloneCount)
  const [animated, setAnimated] = useState(true)
  const [is1024Layout, setIs1024Layout] = useState(() => window.matchMedia('(min-width: 901px) and (max-width: 1100px)').matches)
  const [isMobileLayout, setIsMobileLayout] = useState(() => window.matchMedia('(max-width: 640px)').matches)
  useEffect(() => {
    const mediaQueries = [
      [window.matchMedia('(min-width: 901px) and (max-width: 1100px)'), setIs1024Layout],
      [window.matchMedia('(max-width: 640px)'), setIsMobileLayout],
    ]
    const listeners = mediaQueries.map(([mediaQuery, setLayout]) => {
      const updateLayout = () => setLayout(mediaQuery.matches)
      mediaQuery.addEventListener('change', updateLayout)
      return [mediaQuery, updateLayout]
    })
    return () => listeners.forEach(([mediaQuery, updateLayout]) => mediaQuery.removeEventListener('change', updateLayout))
  }, [])
  const visibleCount = isMobileLayout ? 1.5 : is1024Layout ? 2 : 3
  const step = viewportWidth ? (viewportWidth - 10 * (visibleCount - 1)) / visibleCount + 10 : 0

  useEffect(() => {
    const viewport = viewportRef.current
    if (!viewport) return undefined
    const observer = new ResizeObserver(([entry]) => setViewportWidth(entry.contentRect.width))
    observer.observe(viewport)
    return () => observer.disconnect()
  }, [])

  const move = (direction) => {
    if (movingRef.current) return
    movingRef.current = true
    setPosition((current) => current + direction)
  }

  const finishTransition = (event) => {
    if (event.target !== event.currentTarget || event.propertyName !== 'transform') return
    if (position >= cloneCount + productsInCategory.length) {
      setAnimated(false)
      setPosition(cloneCount)
      requestAnimationFrame(() => {
        setAnimated(true)
        movingRef.current = false
      })
      return
    }
    if (position < cloneCount) {
      setAnimated(false)
      setPosition(cloneCount + productsInCategory.length - 1)
      requestAnimationFrame(() => {
        setAnimated(true)
        movingRef.current = false
      })
      return
    }
    movingRef.current = false
  }

  const startDrag = (event) => {
    if (event.target.closest('button')) return
    dragStartRef.current = event.clientX
    event.currentTarget.setPointerCapture(event.pointerId)
  }

  const finishDrag = (event) => {
    if (dragStartRef.current == null) return
    const distance = event.clientX - dragStartRef.current
    dragStartRef.current = null
    if (Math.abs(distance) > 35) move(distance < 0 ? 1 : -1)
  }

  return (
    <section className="cat-box">
      <div className="cat-head">
        <h2>{category.name}</h2>
        <button className="btn-sm" onClick={() => showToast(`Xem tất cả ${category.name}: Chức năng chưa sẵn sàng`)}>Xem tất cả »</button>
      </div>
      <div className="cat-wrap">
        <button type="button" className="arr prev" aria-label={`Trước: ${category.name}`} onClick={() => move(-1)}><Icon name="chevron"/></button>
        <div className="cat-viewport" ref={viewportRef} onPointerDown={startDrag} onPointerUp={finishDrag} onPointerCancel={() => { dragStartRef.current = null }}>
          <div
            className="cat-row"
            style={{ '--cat-width': `${viewportWidth}px`, transform: `translate3d(${-position * step}px, 0, 0)`, transition: animated ? 'transform 350ms ease' : 'none' }}
            onTransitionEnd={finishTransition}
          >
            {loopProducts.map((product, index) => <ProductCard product={product} compact key={`${category.key}-${product.loopClone || 'real'}-${product.id}-${index}`}/>) }
          </div>
        </div>
        <button type="button" className="arr next" aria-label={`Sau: ${category.name}`} onClick={() => move(1)}><Icon name="chevron"/></button>
      </div>
    </section>
  )
}
function HomePage() {
  const { showToast } = useToast()
  return <>
    <main>
      <Banner item={banners[0]} className="hero"/>
      <div className="container">
        <div className="home-catalog-link"><strong>Khám phá sản phẩm TORANO</strong><ClientLink href="/san-pham">Xem tất cả sản phẩm →</ClientLink></div>
        <VoucherSection/>
        {homeProductSections.map((section) => <ProductSection section={section} key={section.key}/>)}
        <div className="cat-grid">{categories.map((category) => <CategorySection category={category} key={category.key}/>)}</div>
        <section className="combo-section"><div className="sec-head"><h2>Combo Mix &amp; Match</h2><button className="link-all" onClick={() => showToast('Chức năng chưa sẵn sàng')}>Xem tất cả bộ phối</button></div><div className="looks">{looks.map((look) => <a className={`look${look.title || look.savings ? ' has-content' : ''}`} href={`#look-${look.id}`} key={look.id} onClick={(event) => { event.preventDefault(); showToast('Chức năng chưa sẵn sàng') }}><div className="ph"/><div className="look-copy"><strong>{look.title}</strong><span>{look.savings}</span></div></a>)}</div></section>
        <section><div className="sec-head bar"><h2>Công nghệ vải TORANO™</h2></div><div className="tech">{technologies.map((technology) => <a className={`tech-item${technology.title || technology.description ? ' has-content' : ''}`} href="#technology" key={technology.id} onClick={(event) => { event.preventDefault(); showToast('Chức năng chưa sẵn sàng') }}><div className="ph"/><div className="tech-copy"><strong>{technology.title}</strong><p>{technology.description}</p></div></a>)}</div></section>
        <div className="services" id="services">{services.map((service) => <div key={service.title}><Icon name={service.icon}/><p><strong>{service.title}</strong>{service.description && <span>{service.description}</span>}</p></div>)}</div>
      </div>
    </main>
  </>
}

export default HomePage
