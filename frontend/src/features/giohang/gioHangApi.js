import { api } from '../../services/api'

const VOUCHER_STORAGE_KEY = 'torano_cart_voucher'

const AVAILABLE_VOUCHERS = [
  {
    code: 'TORANO50K',
    title: 'GIAM 50.000d',
    description: 'Ap dung cho don hang tu 400.000d',
    minSubtotal: 400000,
    discountAmount: 50000,
    discountPercent: 0,
    maxDiscount: 50000,
  },
  {
    code: 'TORANO100K',
    title: 'GIAM 100.000d',
    description: 'Ap dung cho don hang tu 800.000d',
    minSubtotal: 800000,
    discountAmount: 100000,
    discountPercent: 0,
    maxDiscount: 100000,
  },
]

const SUGGESTED_PRODUCTS = []

function getStoredUser() {
  try {
    const raw = localStorage.getItem('torano-auth')
    const auth = raw ? JSON.parse(raw) : null
    return auth?.token && auth?.user ? auth.user : null
  } catch {
    return null
  }
}

function getMaTaiKhoan() {
  const user = getStoredUser()
  return user?.maTaiKhoan || user?.id || null
}

function buildParam(maTaiKhoan) {
  return maTaiKhoan ? `?maTaiKhoan=${maTaiKhoan}` : ''
}

function emitCartUpdate(items) {
  const totalCount = items.reduce((acc, curr) => acc + (curr.soLuong || 0), 0)
  window.dispatchEvent(new CustomEvent('torano:cart-updated', { detail: { count: totalCount, items } }))
}

function normalizeItems(rawItems, existingItems = []) {
  return (rawItems || []).map((item) => {
    const existing = existingItems.find((e) => e.id === item.id)
    return {
      ...item,
      selected: existing ? existing.selected : true,
    }
  })
}

export const gioHangApi = {
  getCart: async (currentItems = []) => {
    const maTaiKhoan = getMaTaiKhoan()
    if (!maTaiKhoan) throw new Error('Vui lòng đăng nhập để sử dụng giỏ hàng')
    // Propagate failures so the page shows an error, not an empty cart.
    const res = await api.get(`/gio-hang${buildParam(maTaiKhoan)}`)
    const items = normalizeItems(res?.data?.items, currentItems)
    emitCartUpdate(items)
    return { success: true, data: items }
  },

  // Counts are read from the account's database cart, never browser guest storage.
  getCartCount: () => 0,
  fetchCartCount: async () => {
    const maTaiKhoan = getMaTaiKhoan()
    if (!maTaiKhoan) return 0
    try {
      const res = await api.get('/gio-hang/count' + buildParam(maTaiKhoan))
      return res?.data ?? 0
    } catch {
      return 0
    }
  },

  themSanPham: async (maTaiKhoan, payload) => {
    const accountId = getMaTaiKhoan()
    if (!accountId) throw new Error('Vui lòng đăng nhập để sử dụng giỏ hàng')
    maTaiKhoan = accountId
    const res = await api.post(`/gio-hang/items${buildParam(maTaiKhoan)}`, payload)
    if (res?.data) {
      const items = res.data.items || []
      const totalCount = res.data.tongSoLuong ?? items.reduce((acc, curr) => acc + (curr.soLuong || 0), 0)
      window.dispatchEvent(new CustomEvent('torano:cart-updated', {
        detail: { count: totalCount, items }
      }))
    }
    return res
  },

  updateQuantity: async (itemId, newQuantity, currentItems = []) => {
    const maTaiKhoan = getMaTaiKhoan()
    if (!maTaiKhoan) throw new Error('Vui long dang nhap de su dung gio hang')
    const res = await api.put(`/gio-hang/items/${itemId}${buildParam(maTaiKhoan)}`, { soLuong: newQuantity })
    const items = normalizeItems(res?.data?.items, currentItems)
    emitCartUpdate(items)
    return { success: true, data: items }
  },

  toggleSelectItem: async (itemId, currentItems = []) => {
    const updated = currentItems.map((item) =>
      item.id === itemId ? { ...item, selected: !item.selected } : item
    )
    emitCartUpdate(updated)
    return { success: true, data: updated }
  },

  toggleSelectAll: async (isSelected, currentItems = []) => {
    const updated = currentItems.map((item) => ({ ...item, selected: isSelected }))
    emitCartUpdate(updated)
    return { success: true, data: updated }
  },

  removeItem: async (itemId, currentItems = []) => {
    const maTaiKhoan = getMaTaiKhoan()
    if (!maTaiKhoan) throw new Error('Vui long dang nhap de su dung gio hang')
    const res = await api.delete(`/gio-hang/items/${itemId}${buildParam(maTaiKhoan)}`)
    const items = normalizeItems(res?.data?.items, currentItems)
    emitCartUpdate(items)
    return { success: true, data: items }
  },

  removeSelected: async (selectedIds, currentItems = []) => {
    const maTaiKhoan = getMaTaiKhoan()
    if (!maTaiKhoan) throw new Error('Vui long dang nhap de su dung gio hang')
    const res = await api.deleteWithBody(
      `/gio-hang/items/selected${buildParam(maTaiKhoan)}`,
      selectedIds
    )
    const items = normalizeItems(res?.data?.items, currentItems)
    emitCartUpdate(items)
    return { success: true, data: items }
  },

  clearCart: async () => {
    const maTaiKhoan = getMaTaiKhoan()
    if (!maTaiKhoan) throw new Error('Vui long dang nhap de su dung gio hang')
    await api.delete(`/gio-hang/clear${buildParam(maTaiKhoan)}`)
    emitCartUpdate([])
    return { success: true, data: [] }
  },

  getAvailableVouchers: () => AVAILABLE_VOUCHERS,

  getSuggestedProducts: () => SUGGESTED_PRODUCTS,

  getSavedVoucher: () => {
    try {
      const saved = localStorage.getItem(VOUCHER_STORAGE_KEY)
      return saved ? JSON.parse(saved) : null
    } catch {
      return null
    }
  },

  applyVoucher: (code, subtotal) => {
    const normalizedCode = (code || '').trim().toUpperCase()
    const voucher = AVAILABLE_VOUCHERS.find((v) => v.code === normalizedCode)
    if (!voucher) {
      return { success: false, message: 'Ma uu dai khong hop le hoac da het han.' }
    }
    if (subtotal < voucher.minSubtotal) {
      const missing = voucher.minSubtotal - subtotal
      return {
        success: false,
        message: `Don hang chua dat muc toi thieu ${voucher.minSubtotal.toLocaleString('vi-VN')}d (con thieu ${missing.toLocaleString('vi-VN')}d).`,
      }
    }
    let calculatedDiscount = voucher.discountAmount
    if (voucher.discountPercent > 0) {
      calculatedDiscount = Math.min((subtotal * voucher.discountPercent) / 100, voucher.maxDiscount)
    }
    const applied = { ...voucher, calculatedDiscount }
    localStorage.setItem(VOUCHER_STORAGE_KEY, JSON.stringify(applied))
    return { success: true, voucher: applied }
  },

  removeSavedVoucher: () => {
    localStorage.removeItem(VOUCHER_STORAGE_KEY)
  },

  checkout: async (checkoutPayload) => {
    await new Promise((resolve) => setTimeout(resolve, 800))
    return {
      success: true,
      orderCode: `TORANO-ORD-${Math.floor(100000 + Math.random() * 900000)}`,
      totalPaid: checkoutPayload.total,
    }
  },
}