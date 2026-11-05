import { api } from '../../services/api'

const VOUCHER_STORAGE_KEY = 'torano_cart_voucher'

const INITIAL_MOCK_ITEMS = [
  {
    id: 'cart-item-1',
    chiTietSanPhamId: 1,
    maSp: 'POLO-TOR-01',
    tenSp: 'AO POLO PIQUE NAM PHOI BO CO REGULAR FIT',
    hinhAnh: 'https://images.unsplash.com/photo-1581655353564-df123a1eb820?w=600&auto=format&fit=crop&q=80',
    mauSac: 'Xanh Navy',
    mauSacHex: '#1A2B49',
    kichThuoc: 'L',
    donGia: 385000,
    soLuong: 2,
    tonKho: 45,
    selected: true,
  },
  {
    id: 'cart-item-2',
    chiTietSanPhamId: 2,
    maSp: 'QUAN-AU-02',
    tenSp: 'QUAN AU NAM SLIMFIT CO GIAN THOI TRANG CONG SO',
    hinhAnh: 'https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=600&auto=format&fit=crop&q=80',
    mauSac: 'Den Tuyen',
    mauSacHex: '#121212',
    kichThuoc: '32',
    donGia: 495000,
    soLuong: 1,
    tonKho: 30,
    selected: true,
  },
  {
    id: 'cart-item-3',
    chiTietSanPhamId: 3,
    maSp: 'SOMI-NANO-03',
    tenSp: 'AO SO MI NAM DAI TAY CHONG NHAN NANO PREMIUM',
    hinhAnh: 'https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=600&auto=format&fit=crop&q=80',
    mauSac: 'Trang Sua',
    mauSacHex: '#F8F9FA',
    kichThuoc: 'XL',
    donGia: 520000,
    soLuong: 1,
    tonKho: 25,
    selected: true,
  },
]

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
    const raw = localStorage.getItem('torano_user') || localStorage.getItem('torano-auth')
    if (!raw) return null
    const parsed = JSON.parse(raw)
    return parsed.user || parsed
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
  resetMockCart: () => {
    return INITIAL_MOCK_ITEMS
  },

  getCart: async (currentItems = []) => {
    const maTaiKhoan = getMaTaiKhoan()
    if (!maTaiKhoan) {
      return { success: true, data: [] }
    }
    try {
      const res = await api.get(`/gio-hang${buildParam(maTaiKhoan)}`)
      const items = normalizeItems(res?.data?.items, currentItems)
      emitCartUpdate(items)
      return { success: true, data: items }
    } catch {
      return { success: true, data: [] }
    }
  },

  getCartCount: () => {
    try {
      const user = getStoredUser()
      if (!user) {
        const guestCart = JSON.parse(localStorage.getItem('torano_guest_cart') || '[]')
        return guestCart.reduce((acc, curr) => acc + (curr.soLuong || 0), 0)
      }
    } catch {}
    return 0
  },
  fetchCartCount: async () => {
    const maTaiKhoan = getMaTaiKhoan()
    if (!maTaiKhoan) {
      try {
        const guestCart = JSON.parse(localStorage.getItem('torano_guest_cart') || '[]')
        return guestCart.reduce((acc, curr) => acc + (curr.soLuong || 0), 0)
      } catch {
        return 0
      }
    }
    try {
      const res = await api.get('/gio-hang/count' + buildParam(maTaiKhoan))
      return res?.data ?? 0
    } catch {
      return 0
    }
  },

  themSanPham: async (maTaiKhoan, payload) => {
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