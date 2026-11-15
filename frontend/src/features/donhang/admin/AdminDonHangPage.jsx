import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useToast } from '../../../context/ToastContext'
import { donHangApi } from '../donHangApi'
import IconSprite from './components/IconSprite'
import {
  ORDER_STATUSES,
  getOrderTotal,
} from './donHangMockData'
import OrderStats from './components/OrderStats'
import OrderTable from './components/OrderTable'
import OrderDetail from './components/OrderDetail'
import { ConfirmOrderModal, OrderFilterModal, OrderDateFilterModal, PaymentFilterModal, ProvinceFilterModal } from './components/OrderModals'
import { VIETNAM_PROVINCES } from './vietnamProvinces'
import './AdminDonHangPage.css'

const INITIAL_FILTERS = {
  keyword: '',
  statuses: ORDER_STATUSES,
  payments: ['paid', 'unpaid'],
  sort: null,
}

const BACKEND_STATUSES = {
  CHO_XAC_NHAN: ORDER_STATUSES[0],
  DANG_XU_LY: ORDER_STATUSES[1],
  DANG_GIAO: ORDER_STATUSES[2],
  HOAN_THANH: ORDER_STATUSES[3],
  DA_HUY: 'Đã hủy',
}

const STATUS_TO_BACKEND = {
  [ORDER_STATUSES[0]]: 'CHO_XAC_NHAN',
  [ORDER_STATUSES[1]]: 'DANG_XU_LY',
  [ORDER_STATUSES[2]]: 'DANG_GIAO',
  [ORDER_STATUSES[3]]: 'HOAN_THANH',
  'Đã hủy': 'DA_HUY',
}

function buildAdminOrderFilters(filters, dateRange, selectedProvinces) {
  const params = new URLSearchParams()
  if (filters.statuses.length < ORDER_STATUSES.length) {
    params.set('filterStatuses', 'true')
    filters.statuses.forEach((status) => {
      if (STATUS_TO_BACKEND[status]) params.append('statuses', STATUS_TO_BACKEND[status])
    })
  }

  params.set('filterPayments', 'true')
  filters.payments.forEach((payment) => params.append('paid', payment === 'paid' ? 'true' : 'false'))

  if (dateRange.start) params.set('dateFrom', dateRange.start)
  if (dateRange.end) params.set('dateTo', dateRange.end)

  const keyword = filters.keyword.trim().replace(/^#/, '')
  if (keyword) params.set('keyword', keyword)

  if (selectedProvinces.length !== VIETNAM_PROVINCES.length) {
    params.set('filterProvinces', 'true')
    VIETNAM_PROVINCES
      .filter((province) => selectedProvinces.includes(province.name))
      .flatMap((province) => province.aliases)
      .forEach((alias) => params.append('provinceAliases', alias))
  }
  return params
}

function mapBackendOrder(order) {
  return {
    id: order.maDonHang,
    date: String(order.ngayLap || '').slice(0, 10),
    name: order.tenKhachHang || 'Khách hàng',
    phone: order.soDienThoai || '',
    addr: order.diaChiGiaoHang || '',
    paid: order.trangThaiThanhToan === 'DA_THANH_TOAN',
    status: BACKEND_STATUSES[order.trangThai] || 'Đã hủy',
    ship: order.tenPhuongThucVanChuyen || '',
    note: order.ghiChu || '',
    total: order.thanhTien == null ? undefined : Number(order.thanhTien),
    discount: Number(order.tienGiamGia || 0),
    fee: Number(order.phiVanChuyen || 0),
    items: (order.items || []).map((item) => ({
      sku: `SP${item.maSanPham ?? item.chiTietSanPhamId}`,
      name: item.tenSanPham || 'Sản phẩm',
      color: item.tenMau || '',
      size: item.tenKichThuoc || '',
      qty: Number(item.soLuong || 0),
      price: Number(item.giaBan || 0),
    })),
  }
}

function setOrdersIfChanged(setter, nextOrders) {
  const nextSnapshot = JSON.stringify(nextOrders)
  setter((currentOrders) => JSON.stringify(currentOrders) === nextSnapshot ? currentOrders : nextOrders)
}

function AdminDonHangPage() {
  const { showToast } = useToast()
  const [orders, setOrders] = useState([])
  const [filteredOrders, setFilteredOrders] = useState([])
  const [isLoading, setIsLoading] = useState(true)
  const [loadError, setLoadError] = useState('')
  const [isSavingAction, setIsSavingAction] = useState(false)
  const [filters, setFilters] = useState(INITIAL_FILTERS)
  const [view, setView] = useState('list')
  const [selectedOrderId, setSelectedOrderId] = useState(null)
  const [modal, setModal] = useState(null)
  const [isFilterModalOpen, setIsFilterModalOpen] = useState(false)
  const [isDateFilterOpen, setIsDateFilterOpen] = useState(false)
  const [dateRange, setDateRange] = useState({ start: '', end: '' })
  const [selectedProvinces, setSelectedProvinces] = useState(() => VIETNAM_PROVINCES.map((province) => province.name))
  const [isProvinceFilterOpen, setIsProvinceFilterOpen] = useState(false)
  const latestRequestId = useRef(0)
  const filterParams = useMemo(
    () => buildAdminOrderFilters(filters, dateRange, selectedProvinces),
    [dateRange, filters, selectedProvinces],
  )
  const selectedOrder = useMemo(
    () => orders.find((order) => order.id === selectedOrderId) || null,
    [orders, selectedOrderId],
  )

  const loadOrders = useCallback(async ({ silent = false } = {}) => {
    try {
      const response = await donHangApi.getAdminOrders()
      setOrdersIfChanged(setOrders, (response.data || []).map(mapBackendOrder))
    } catch (error) {
      if (!silent) showToast(error.message || 'Không tải được thống kê đơn hàng từ máy chủ.')
    }
  }, [showToast])

  const loadFilteredOrders = useCallback(async (params, { showLoading = false, silent = false } = {}) => {
    const requestId = ++latestRequestId.current
    if (showLoading) setIsLoading(true)
    setLoadError('')
    try {
      const response = await donHangApi.getAdminOrders(params)
      if (requestId !== latestRequestId.current) return
      setOrdersIfChanged(setFilteredOrders, (response.data || []).map(mapBackendOrder))
    } catch (error) {
      if (requestId !== latestRequestId.current) return
      if (silent) return
      setFilteredOrders([])
      setLoadError(error.message || 'Không tải được danh sách đơn hàng từ máy chủ.')
      showToast(error.message || 'Không tải được danh sách đơn hàng từ máy chủ.')
    } finally {
      if (showLoading && requestId === latestRequestId.current) setIsLoading(false)
    }
  }, [showToast])

  useEffect(() => {
    loadOrders()
  }, [loadOrders])

  useEffect(() => {
    const debounce = window.setTimeout(() => loadFilteredOrders(filterParams, { showLoading: true }), 250)
    return () => window.clearTimeout(debounce)
  }, [filterParams, loadFilteredOrders])

  useEffect(() => {
    const refreshTimer = window.setInterval(() => {
      loadOrders({ silent: true })
      loadFilteredOrders(filterParams, { silent: true })
    }, 5000)
    return () => window.clearInterval(refreshTimer)
  }, [filterParams, loadFilteredOrders, loadOrders])

  const visibleOrders = useMemo(() => {
    const result = [...filteredOrders]
    if (filters.sort) {
      const { key, direction } = filters.sort
      result.sort((left, right) => {
        const comparison = key === 'date'
          ? left.date.localeCompare(right.date)
          : getOrderTotal(left) - getOrderTotal(right)
        return comparison * direction
      })
    }

    return result
  }, [filters.sort, filteredOrders])

  const setKeyword = (keyword) => setFilters((current) => ({ ...current, keyword }))

  const toggleStatus = (status) => {
    setFilters((current) => {
      const isOnlySelected = current.statuses.length === 1 && current.statuses[0] === status
      return {
        ...current,
        statuses: isOnlySelected ? ORDER_STATUSES : [status],
      }
    })
  }

  const setStatuses = (statuses) =>
    setFilters((current) => ({ ...current, statuses: [...statuses] }))

  const [isPaymentFilterOpen, setIsPaymentFilterOpen] = useState(false)
  const openPaymentFilter = () => setIsPaymentFilterOpen(true)
  const closePaymentFilter = () => setIsPaymentFilterOpen(false)
  const applyPaymentFilter = (payments) => {
    setFilters((current) => ({ ...current, payments: [...payments] }))
    closePaymentFilter()
  }

  const toggleSort = (key) => {
    setFilters((current) => ({
      ...current,
      sort: {
        key,
        direction: current.sort?.key === key ? -current.sort.direction : 1,
      },
    }))
  }

  const openOrder = (orderId) => {
    setSelectedOrderId(orderId)
    setView('detail')
  }

  const showOrderList = () => setView('list')
  const openOrderFilter = () => setIsFilterModalOpen(true)
  const openDateFilter = () => setIsDateFilterOpen(true)
  const openProvinceFilter = () => setIsProvinceFilterOpen(true)
  const closeProvinceFilter = () => setIsProvinceFilterOpen(false)

  const requestAction = (type, orderId) => {
    setSelectedOrderId(orderId)
    setModal({ type, orderId })
  }

  const closeModal = () => setModal(null)
  const closeFilterModal = () => setIsFilterModalOpen(false)
  const closeDateFilter = () => setIsDateFilterOpen(false)

  const applyStatusFilter = (statuses) => {
    setStatuses(statuses)
    closeFilterModal()
  }

  const confirmAction = async () => {
    if (!modal) return
    setIsSavingAction(true)
    try {
      if (modal.type === 'approve') {
        const response = await donHangApi.approveAdminOrder(modal.orderId)
        const updatedOrder = mapBackendOrder(response.data)
        setOrders((current) => current.map((order) => (
          order.id === modal.orderId ? updatedOrder : order
        )))
        await loadFilteredOrders(filterParams)
        showToast(`Đã duyệt đơn #${modal.orderId} (Chờ vận chuyển)`)
      } else if (modal.type === 'ship') {
        const response = await donHangApi.updateAdminOrderStatus(modal.orderId, 'DANG_GIAO')
        const updatedOrder = mapBackendOrder(response.data)
        setOrders((current) => current.map((order) => (
          order.id === modal.orderId ? updatedOrder : order
        )))
        await loadFilteredOrders(filterParams)
        showToast(`Đơn #${modal.orderId} chuyển sang Đang giao`)
      } else if (modal.type === 'complete') {
        const response = await donHangApi.updateAdminOrderStatus(modal.orderId, 'HOAN_THANH')
        const updatedOrder = mapBackendOrder(response.data)
        setOrders((current) => current.map((order) => (
          order.id === modal.orderId ? updatedOrder : order
        )))
        await loadFilteredOrders(filterParams)
        showToast(`Đơn #${modal.orderId} đã Hoàn thành`)
      } else if (modal.type === 'delete') {
        await donHangApi.deleteAdminOrder(modal.orderId)
        setOrders((current) => current.filter((order) => order.id !== modal.orderId))
        setFilteredOrders((current) => current.filter((order) => order.id !== modal.orderId))
        setView('list')
        showToast(`Đã xóa đơn #${modal.orderId}`)
      }
      closeModal()
    } catch (error) {
      showToast(error.message || 'Không thể cập nhật đơn hàng')
    } finally {
      setIsSavingAction(false)
    }
  }

  const notifyUnavailable = () => showToast('Chức năng chưa sẵn sàng')

  return (
    <div className="admin-orders-page">
      <IconSprite />
      <main className="admin-orders-main">
      {view === 'list' ? (
        <>
      {loadError && !isLoading && (
        <div className="admin-order-load-error" role="alert">
          <span>{loadError}</span>
          <button type="button" onClick={() => loadFilteredOrders(filterParams, { showLoading: true })}>Thử tải lại</button>
        </div>
      )}
      <header className="admin-orders-header">
        <div>
          <h1>Quản lý đơn hàng</h1>
        </div>
      </header>

      <OrderStats
        orders={orders}
        selectedStatuses={filters.statuses}
        onSelectStatus={toggleStatus}
      />

      <OrderTable
        orders={visibleOrders}
        emptyMessage={loadError ? 'Chưa tải được dữ liệu đơn hàng.' : 'Không có đơn hàng phù hợp'}
        totalOrders={visibleOrders.length}
        keyword={filters.keyword}
        onKeywordChange={setKeyword}
        selectedStatuses={filters.statuses}
        onStatusesChange={setStatuses}
        onOpenStatusFilter={openOrderFilter}
        onOpenDateFilter={openDateFilter}
        dateRange={dateRange}
        selectedProvinces={selectedProvinces}
        provinceCount={VIETNAM_PROVINCES.length}
        onOpenAddressFilter={openProvinceFilter}
        paymentFilter={filters.payments}
        onOpenPaymentFilter={openPaymentFilter}
        sort={filters.sort}
        onSort={toggleSort}
        onOpenOrder={openOrder}
        onApprove={(orderId) => requestAction('approve', orderId)}
        onShip={(orderId) => requestAction('ship', orderId)}
        onComplete={(orderId) => requestAction('complete', orderId)}
        onDelete={(orderId) => requestAction('delete', orderId)}
      />
        </>
      ) : (
        <OrderDetail
          order={selectedOrder}
          onBack={showOrderList}
          onApprove={(orderId) => requestAction('approve', orderId)}
          onShip={(orderId) => requestAction('ship', orderId)}
          onComplete={(orderId) => requestAction('complete', orderId)}
          onDelete={(orderId) => requestAction('delete', orderId)}
        />
      )}
      </main>
      <ConfirmOrderModal
        type={modal?.type}
        order={orders.find((order) => order.id === modal?.orderId)}
        onClose={closeModal}
        onConfirm={confirmAction}
        isBusy={isSavingAction}
      />
      <OrderFilterModal
        isOpen={isFilterModalOpen}
        selectedStatuses={filters.statuses}
        onClose={closeFilterModal}
        onApply={applyStatusFilter}
      />
      <PaymentFilterModal
        isOpen={isPaymentFilterOpen}
        selectedPayments={filters.payments}
        onClose={closePaymentFilter}
        onApply={applyPaymentFilter}
      />
      <ProvinceFilterModal
        isOpen={isProvinceFilterOpen}
        selectedProvinces={selectedProvinces}
        provinces={VIETNAM_PROVINCES}
        onClose={closeProvinceFilter}
        onApply={(provinces) => {
          setSelectedProvinces(provinces)
          closeProvinceFilter()
        }}
      />
      <OrderDateFilterModal
        isOpen={isDateFilterOpen}
        dateRange={dateRange}
        onClose={closeDateFilter}
        onApply={(nextRange) => {
          setDateRange(nextRange)
          closeDateFilter()
        }}
      />
    </div>
  )
}

export default AdminDonHangPage
