import { useEffect, useState } from 'react'
import { danhMucApi } from '../danhmuc/danhMucApi'
import { mauApi } from '../mau/mauApi'
import { kichThuocApi } from '../kichthuoc/kichThuocApi'
import { sanPhamApi } from './sanPhamApi'
import ConfirmModal from '../../components/ConfirmModal'
import ToastNotification from '../../components/ToastNotification'
import QuickMasterSection from './components/QuickMasterSection'
import VariantMatrixSection from './components/VariantMatrixSection'
import SavedProductList from './components/SavedProductList'
import './SanPhamPage.css'

function SanPhamPage() {
  const [danhMucs, setDanhMucs] = useState([])
  const [maus, setMaus] = useState([])
  const [kichThuocs, setKichThuocs] = useState([])
  const [sanPhams, setSanPhams] = useState([])
  const [chiTietSanPhams, setChiTietSanPhams] = useState([])

  const [newDanhMuc, setNewDanhMuc] = useState('')
  const [newMau, setNewMau] = useState('')
  const [newKichThuoc, setNewKichThuoc] = useState('')

  const [tenSanPham, setTenSanPham] = useState('')
  const [thuongHieu, setThuongHieu] = useState('TORANO')
  const [maDanhMuc, setMaDanhMuc] = useState('')
  const [tinhTrang, setTinhTrang] = useState('DANG_BAN')
  const [moTa, setMoTa] = useState('')
  const [hinhAnhUrls, setHinhAnhUrls] = useState([])
  const [manualImageUrl, setManualImageUrl] = useState('')
  const [uploadingImage, setUploadingImage] = useState(false)

  const [selectedMauIds, setSelectedMauIds] = useState([])
  const [selectedKichThuocIds, setSelectedKichThuocIds] = useState([])
  const [variantMap, setVariantMap] = useState({})
  const [bulkSoLuong, setBulkSoLuong] = useState('50')
  const [bulkDonGia, setBulkDonGia] = useState('350000')

  const [loading, setLoading] = useState(false)
  const [importingExcel, setImportingExcel] = useState(false)
  const [modalLoading, setModalLoading] = useState(false)
  const [errorMsg, setErrorMsg] = useState('')
  const [successMsg, setSuccessMsg] = useState('')
  const [toast, setToast] = useState(null)
  const [confirmState, setConfirmState] = useState({
    isOpen: false,
    variant: 'default',
    badgeText: '',
    title: '',
    message: '',
    subMessage: '',
    confirmLabel: 'XÁC NHẬN',
    onConfirm: null,
  })

  const notify = (type, title, message) => {
    if (type === 'error') {
      setErrorMsg(message)
      setSuccessMsg('')
    } else {
      setSuccessMsg(message)
      setErrorMsg('')
    }
    setToast({ type, title, message })
  }

  const closeConfirmModal = () => {
    if (modalLoading) return
    setConfirmState((prev) => ({ ...prev, isOpen: false, onConfirm: null }))
  }

  const fetchAllData = async () => {
    try {
      const [dmRes, mauRes, ktRes, spRes, ctRes] = await Promise.all([
        danhMucApi.getAll(),
        mauApi.getAll(),
        kichThuocApi.getAll(),
        sanPhamApi.getAll(),
        sanPhamApi.getAllChiTiet(),
      ])
      const dmList = dmRes.data || []
      setDanhMucs(dmList)
      if (dmList.length > 0 && !maDanhMuc) {
        setMaDanhMuc(String(dmList[0].maDanhMuc))
      }
      setMaus(mauRes.data || [])
      setKichThuocs(ktRes.data || [])
      setSanPhams(spRes.data || [])
      setChiTietSanPhams(ctRes.data || [])
    } catch (err) {
      notify(
        'error',
        'LỖI KẾT NỐI DỮ LIỆU',
        err.message || 'Không thể tải dữ liệu từ máy chủ Backend'
      )
    }
  }

  useEffect(() => {
    fetchAllData()
  }, [])

  useEffect(() => {
    setVariantMap((prev) => {
      const next = {}
      selectedMauIds.forEach((maMau) => {
        selectedKichThuocIds.forEach((maKichThuoc) => {
          const key = `${maMau}-${maKichThuoc}`
          if (prev[key]) {
            next[key] = prev[key]
          } else {
            next[key] = {
              maMau,
              maKichThuoc,
              enabled: true,
              soLuongTon: bulkSoLuong || '50',
              donGia: bulkDonGia || '350000',
            }
          }
        })
      })
      return next
    })
  }, [selectedMauIds, selectedKichThuocIds])

  const handleQuickCreateDanhMuc = async (e) => {
    e.preventDefault()
    if (!newDanhMuc.trim()) return
    try {
      const res = await danhMucApi.create({ tenDanhMuc: newDanhMuc.trim() })
      setNewDanhMuc('')
      await fetchAllData()
      if (res.data?.maDanhMuc) {
        setMaDanhMuc(String(res.data.maDanhMuc))
      }
      notify('success', 'THÊM DANH MỤC', `Đã thêm danh mục "${newDanhMuc.trim()}"`)
    } catch (err) {
      notify('error', 'KHÔNG THỂ THÊM DANH MỤC', err.message)
    }
  }

  const handleQuickCreateMau = async (e) => {
    e.preventDefault()
    if (!newMau.trim()) return
    try {
      await mauApi.create({ tenMau: newMau.trim() })
      setNewMau('')
      await fetchAllData()
      notify('success', 'THÊM MÀU SẮC', `Đã thêm màu sắc "${newMau.trim()}"`)
    } catch (err) {
      notify('error', 'KHÔNG THỂ THÊM MÀU SẮC', err.message)
    }
  }

  const handleQuickCreateKichThuoc = async (e) => {
    e.preventDefault()
    if (!newKichThuoc.trim()) return
    try {
      await kichThuocApi.create({ tenKichThuoc: newKichThuoc.trim() })
      setNewKichThuoc('')
      await fetchAllData()
      notify('success', 'THÊM KÍCH THƯỚC', `Đã thêm kích thước "${newKichThuoc.trim()}"`)
    } catch (err) {
      notify('error', 'KHÔNG THỂ THÊM KÍCH THƯỚC', err.message)
    }
  }

  const toggleMau = (maMau) => {
    setSelectedMauIds((prev) =>
      prev.includes(maMau) ? prev.filter((id) => id !== maMau) : [...prev, maMau]
    )
  }

  const toggleKichThuoc = (maKichThuoc) => {
    setSelectedKichThuocIds((prev) =>
      prev.includes(maKichThuoc)
        ? prev.filter((id) => id !== maKichThuoc)
        : [...prev, maKichThuoc]
    )
  }

  const updateVariantField = (key, field, value) => {
    setVariantMap((prev) => ({
      ...prev,
      [key]: {
        ...prev[key],
        [field]: value,
      },
    }))
  }

  const handleApplyBulk = () => {
    setVariantMap((prev) => {
      const updated = { ...prev }
      Object.keys(updated).forEach((key) => {
        if (updated[key].enabled) {
          updated[key] = {
            ...updated[key],
            soLuongTon: bulkSoLuong,
            donGia: bulkDonGia,
          }
        }
      })
      return updated
    })
  }

  const handleUploadFiles = async (e) => {
    const files = e.target.files
    if (!files || files.length === 0) return
    setUploadingImage(true)
    try {
      const res = await sanPhamApi.uploadImages(files)
      const uploaded = res.data || []
      setHinhAnhUrls((prev) => [...prev, ...uploaded])
      notify(
        'success',
        'UPLOAD CLOUDINARY',
        `Đã tải lên thành công ${uploaded.length} hình ảnh sản phẩm`
      )
    } catch (err) {
      notify(
        'error',
        'LỖI TẢI ẢNH',
        err.message || 'Không thể tải ảnh lên Cloudinary'
      )
    } finally {
      setUploadingImage(false)
      e.target.value = ''
    }
  }

  const handleAddManualUrl = () => {
    if (!manualImageUrl.trim()) return
    setHinhAnhUrls((prev) => [...prev, manualImageUrl.trim()])
    setManualImageUrl('')
  }

  const handleRemoveImage = (index) => {
    setHinhAnhUrls((prev) => prev.filter((_, idx) => idx !== index))
  }

  const generatedKeys = []
  selectedMauIds.forEach((maMau) => {
    selectedKichThuocIds.forEach((maKichThuoc) => {
      generatedKeys.push(`${maMau}-${maKichThuoc}`)
    })
  })

  const enabledVariants = generatedKeys
    .map((key) => variantMap[key])
    .filter((item) => item && item.enabled)

  const handleCreateProductAndVariants = async (e) => {
    e.preventDefault()

    if (!tenSanPham.trim()) {
      notify('error', 'THIẾU THÔNG TIN', 'Vui lòng nhập tên sản phẩm')
      return
    }
    if (!maDanhMuc) {
      notify('error', 'THIẾU THÔNG TIN', 'Vui lòng chọn danh mục sản phẩm')
      return
    }
    if (enabledVariants.length === 0) {
      notify(
        'error',
        'CHƯA CHỌN BIẾN THỂ',
        'Vui lòng tích chọn ít nhất 1 biến thể (Màu sắc + Kích thước) để bán'
      )
      return
    }

    for (const v of enabledVariants) {
      if (Number(v.soLuongTon) < 0 || isNaN(Number(v.soLuongTon))) {
        notify('error', 'DỮ LIỆU KHÔNG HỢP LỆ', 'Số lượng tồn của biến thể phải >= 0')
        return
      }
      if (Number(v.donGia) < 1000 || isNaN(Number(v.donGia))) {
        notify(
          'error',
          'DỮ LIỆU KHÔNG HỢP LỆ',
          'Đơn giá của biến thể phải từ 1.000đ trở lên'
        )
        return
      }
    }

    setLoading(true)
    try {
      const spRes = await sanPhamApi.create({
        tenSanPham: tenSanPham.trim(),
        thuongHieu: thuongHieu.trim(),
        moTa: moTa.trim(),
        tinhTrang,
        maDanhMuc: Number(maDanhMuc),
        hinhAnh: hinhAnhUrls,
      })

      const createdSanPham = spRes.data
      const createdMaSanPham = createdSanPham.maSanPham

      for (const variant of enabledVariants) {
        await sanPhamApi.createChiTiet({
          maSanPham: createdMaSanPham,
          maMau: Number(variant.maMau),
          maKichThuoc: Number(variant.maKichThuoc),
          soLuongTon: Number(variant.soLuongTon),
          donGia: Number(variant.donGia),
          tinhTrang: 'DANG_BAN',
        })
      }

      notify(
        'success',
        'TẠO SẢN PHẨM THÀNH CÔNG',
        `Đã lưu "${createdSanPham.tenSanPham}" (#${createdMaSanPham}) cùng ${enabledVariants.length}/${generatedKeys.length} biến thể được chọn!`
      )
      setTenSanPham('')
      setMoTa('')
      setHinhAnhUrls([])
      setSelectedMauIds([])
      setSelectedKichThuocIds([])
      setVariantMap({})
      await fetchAllData()
    } catch (err) {
      notify(
        'error',
        'LỖI LƯU SẢN PHẨM',
        err.message || 'Có lỗi xảy ra khi lưu sản phẩm và biến thể'
      )
    } finally {
      setLoading(false)
    }
  }

  const requestStopSanPham = (sp) => {
    setConfirmState({
      isOpen: true,
      variant: 'danger',
      badgeText: 'TẠM NGỪNG KINH DOANH',
      title: 'XÁC NHẬN NGỪNG KINH DOANH SẢN PHẨM',
      message: `Bạn có chắc chắn muốn chuyển sản phẩm "${sp.tenSanPham}" (#${sp.maSanPham}) sang trạng thái Ngừng kinh doanh?`,
      subMessage:
        'Dữ liệu sản phẩm và các biến thể vẫn được lưu trữ an toàn. Bạn có thể bấm "Mở bán lại" bất cứ lúc nào.',
      confirmLabel: 'NGỪNG KINH DOANH',
      onConfirm: async () => {
        setModalLoading(true)
        try {
          await sanPhamApi.delete(sp.maSanPham)
          await fetchAllData()
          notify(
            'warning',
            'ĐÃ NGỪNG KINH DOANH SẢN PHẨM',
            `Sản phẩm "${sp.tenSanPham}" (#${sp.maSanPham}) đã chuyển sang trạng thái Ngừng kinh doanh.`
          )
          setConfirmState((prev) => ({ ...prev, isOpen: false }))
        } catch (err) {
          notify('error', 'KHÔNG THỂ NGỪNG KINH DOANH', err.message)
        } finally {
          setModalLoading(false)
        }
      },
    })
  }

  const requestRestoreSanPham = (sp) => {
    setConfirmState({
      isOpen: true,
      variant: 'restore',
      badgeText: 'KHÔI PHỤC KINH DOANH',
      title: 'MỞ BÁN LẠI SẢN PHẨM',
      message: `Bạn muốn mở bán lại sản phẩm "${sp.tenSanPham}" (#${sp.maSanPham}) trên hệ thống?`,
      subMessage:
        'Trạng thái sản phẩm sẽ được chuyển ngay lập tức về "Đang bán".',
      confirmLabel: 'MỞ BÁN LẠI NGAY',
      onConfirm: async () => {
        setModalLoading(true)
        try {
          await sanPhamApi.restore(sp.maSanPham)
          await fetchAllData()
          notify(
            'success',
            'ĐÃ MỞ BÁN LẠI SẢN PHẨM',
            `Sản phẩm "${sp.tenSanPham}" (#${sp.maSanPham}) đã hoạt động trở lại (Đang bán).`
          )
          setConfirmState((prev) => ({ ...prev, isOpen: false }))
        } catch (err) {
          notify('error', 'KHÔNG THỂ MỞ BÁN LẠI', err.message)
        } finally {
          setModalLoading(false)
        }
      },
    })
  }

  const requestSoftDeleteVariant = (ct, tenSanPhamParent) => {
    setConfirmState({
      isOpen: true,
      variant: 'warning',
      badgeText: 'NGỪNG BÁN BIẾN THỂ',
      title: 'XÁC NHẬN NGỪNG KINH DOANH BIẾN THỂ',
      message: `Chuyển biến thể Màu ${ct.tenMau} — Size ${ct.tenKichThuoc} của sản phẩm "${tenSanPhamParent}" sang trạng thái Ngừng kinh doanh?`,
      subMessage: `Mã biến thể: #${ct.id} | Tồn kho: ${ct.soLuongTon} | Đơn giá: ${Number(
        ct.donGia
      ).toLocaleString('vi-VN')} ₫. Bạn vẫn có thể Mở bán lại sau này.`,
      confirmLabel: 'NGỪNG KINH DOANH',
      onConfirm: async () => {
        setModalLoading(true)
        try {
          await sanPhamApi.deleteChiTiet(ct.id)
          await fetchAllData()
          notify(
            'warning',
            'ĐÃ NGỪNG BÁN BIẾN THỂ',
            `Biến thể #${ct.id} (${ct.tenMau} - Size ${ct.tenKichThuoc}) đã chuyển sang Ngừng kinh doanh.`
          )
          setConfirmState((prev) => ({ ...prev, isOpen: false }))
        } catch (err) {
          notify('error', 'LỖI NGỪNG BÁN BIẾN THỂ', err.message)
        } finally {
          setModalLoading(false)
        }
      },
    })
  }

  const requestRestoreVariant = (ct, tenSanPhamParent) => {
    setConfirmState({
      isOpen: true,
      variant: 'restore',
      badgeText: 'MỞ BÁN LẠI BIẾN THỂ',
      title: 'XÁC NHẬN MỞ BÁN LẠI BIẾN THỂ',
      message: `Khôi phục biến thể Màu ${ct.tenMau} — Size ${ct.tenKichThuoc} của sản phẩm "${tenSanPhamParent}" về trạng thái Đang bán?`,
      subMessage: `Mã biến thể: #${ct.id} | Tồn kho hiện tại: ${ct.soLuongTon} | Đơn giá: ${Number(
        ct.donGia
      ).toLocaleString('vi-VN')} ₫.`,
      confirmLabel: 'MỞ BÁN LẠI',
      onConfirm: async () => {
        setModalLoading(true)
        try {
          await sanPhamApi.restoreChiTiet(ct.id)
          await fetchAllData()
          notify(
            'success',
            'ĐÃ MỞ BÁN LẠI BIẾN THỂ',
            `Biến thể #${ct.id} (${ct.tenMau} - Size ${ct.tenKichThuoc}) đã chuyển về trạng thái Đang bán.`
          )
          setConfirmState((prev) => ({ ...prev, isOpen: false }))
        } catch (err) {
          notify('error', 'LỖI MỞ BÁN LẠI BIẾN THỂ', err.message)
        } finally {
          setModalLoading(false)
        }
      },
    })
  }

  const handleImportExcel = async (e) => {
    const file = e.target.files?.[0]
    if (!file) return
    setImportingExcel(true)
    try {
      const res = await sanPhamApi.importExcel(file)
      const importedCount = res.data?.length || 0
      notify(
        'success',
        'IMPORT EXCEL THÀNH CÔNG',
        `Đã nhập thành công ${importedCount} sản phẩm mới cùng các biến thể từ file Excel!`
      )
      await fetchAllData()
    } catch (err) {
      notify(
        'error',
        'LỖI IMPORT EXCEL',
        err.message || 'Không thể nhập dữ liệu từ file Excel'
      )
    } finally {
      setImportingExcel(false)
      e.target.value = ''
    }
  }

  const getMauName = (maMau) =>
    maus.find((m) => m.maMau === Number(maMau))?.tenMau || `Màu #${maMau}`

  const getKichThuocName = (maKichThuoc) =>
    kichThuocs.find((k) => k.maKichThuoc === Number(maKichThuoc))?.tenKichThuoc ||
    `Size #${maKichThuoc}`

  return (
    <div className="sp-container">
      <ToastNotification toast={toast} onClose={() => setToast(null)} />

      <ConfirmModal
        isOpen={confirmState.isOpen}
        variant={confirmState.variant}
        badgeText={confirmState.badgeText}
        title={confirmState.title}
        message={confirmState.message}
        subMessage={confirmState.subMessage}
        confirmLabel={confirmState.confirmLabel}
        loading={modalLoading}
        onConfirm={confirmState.onConfirm}
        onCancel={closeConfirmModal}
      />

      <div className="sp-header">
        <div>
          <h1>QUẢN LÝ SẢN PHẨM & BIẾN THỂ</h1>
          <p>
            Chọn nhiều Màu sắc & Kích thước để sinh ma trận tổ hợp, tích chọn những biến thể thực tế có bán
          </p>
        </div>
        <div className="sp-header-actions">
          <label className="btn-excel-label">
            {importingExcel ? 'ĐANG IMPORT EXCEL...' : 'NHẬP TỪ EXCEL (.XLSX)'}
            <input
              type="file"
              accept=".xlsx,.xls"
              onChange={handleImportExcel}
              disabled={importingExcel}
              style={{ display: 'none' }}
            />
          </label>
          <button type="button" className="btn-refresh" onClick={fetchAllData}>
            LÀM MỚI DỮ LIỆU
          </button>
        </div>
      </div>

      {errorMsg && <div className="sp-alert sp-alert-error">{errorMsg}</div>}
      {successMsg && <div className="sp-alert sp-alert-success">{successMsg}</div>}

      <QuickMasterSection
        danhMucs={danhMucs}
        maus={maus}
        kichThuocs={kichThuocs}
        newDanhMuc={newDanhMuc}
        setNewDanhMuc={setNewDanhMuc}
        newMau={newMau}
        setNewMau={setNewMau}
        newKichThuoc={newKichThuoc}
        setNewKichThuoc={setNewKichThuoc}
        onCreateDanhMuc={handleQuickCreateDanhMuc}
        onCreateMau={handleQuickCreateMau}
        onCreateKichThuoc={handleQuickCreateKichThuoc}
      />

      <form className="sp-main-form" onSubmit={handleCreateProductAndVariants}>
        <div className="sp-form-grid">
          <div className="sp-panel">
            <div className="sp-panel-head">
              <h2>THÔNG TIN SẢN PHẨM CHUNG</h2>
            </div>

            <div className="sp-field">
              <label>TÊN SẢN PHẨM *</label>
              <input
                type="text"
                placeholder="VD: ÁO SƠ MI BAMBOO DÀI TAY TORANO"
                value={tenSanPham}
                onChange={(e) => setTenSanPham(e.target.value)}
                required
              />
            </div>

            <div className="sp-row-2">
              <div className="sp-field">
                <label>DANH MỤC *</label>
                <select
                  value={maDanhMuc}
                  onChange={(e) => setMaDanhMuc(e.target.value)}
                  required
                >
                  <option value="">-- Chọn danh mục --</option>
                  {danhMucs.map((dm) => (
                    <option key={dm.maDanhMuc} value={dm.maDanhMuc}>
                      {dm.tenDanhMuc} (#{dm.maDanhMuc})
                    </option>
                  ))}
                </select>
              </div>

              <div className="sp-field">
                <label>THƯƠNG HIỆU</label>
                <input
                  type="text"
                  value={thuongHieu}
                  onChange={(e) => setThuongHieu(e.target.value)}
                />
              </div>
            </div>

            <div className="sp-field">
              <label>TÌNH TRẠNG KINH DOANH</label>
              <select value={tinhTrang} onChange={(e) => setTinhTrang(e.target.value)}>
                <option value="DANG_BAN">Đang bán</option>
                <option value="NGUNG_KINH_DOANH">Ngừng kinh doanh</option>
              </select>
            </div>

            <div className="sp-field">
              <label>MÔ TẢ SẢN PHẨM</label>
              <textarea
                rows={3}
                placeholder="Chất liệu, phom dáng, hướng dẫn bảo quản..."
                value={moTa}
                onChange={(e) => setMoTa(e.target.value)}
              />
            </div>

            <div className="sp-field">
              <label>HÌNH ẢNH SẢN PHẨM (CLOUDINARY / URL)</label>
              <div className="upload-box">
                <input
                  type="file"
                  multiple
                  accept="image/*"
                  onChange={handleUploadFiles}
                  disabled={uploadingImage}
                />
                {uploadingImage && (
                  <span className="uploading-badge">Đang tải ảnh lên Cloudinary...</span>
                )}
              </div>

              <div className="manual-url-row">
                <input
                  type="url"
                  placeholder="Hoặc dán trực tiếp URL hình ảnh..."
                  value={manualImageUrl}
                  onChange={(e) => setManualImageUrl(e.target.value)}
                />
                <button type="button" onClick={handleAddManualUrl}>
                  THÊM LINK
                </button>
              </div>

              {hinhAnhUrls.length > 0 && (
                <div className="image-preview-list">
                  {hinhAnhUrls.map((url, idx) => (
                    <div key={idx} className="image-preview-item">
                      <img src={url} alt={`preview-${idx}`} />
                      <button
                        type="button"
                        onClick={() => handleRemoveImage(idx)}
                        title="Xóa ảnh"
                      >
                        ×
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>

          <VariantMatrixSection
            maus={maus}
            kichThuocs={kichThuocs}
            selectedMauIds={selectedMauIds}
            selectedKichThuocIds={selectedKichThuocIds}
            onToggleMau={toggleMau}
            onToggleKichThuoc={toggleKichThuoc}
            generatedKeys={generatedKeys}
            enabledVariants={enabledVariants}
            variantMap={variantMap}
            onUpdateVariantField={updateVariantField}
            bulkSoLuong={bulkSoLuong}
            setBulkSoLuong={setBulkSoLuong}
            bulkDonGia={bulkDonGia}
            setBulkDonGia={setBulkDonGia}
            onApplyBulk={handleApplyBulk}
            getMauName={getMauName}
            getKichThuocName={getKichThuocName}
            loading={loading}
          />
        </div>
      </form>

      <SavedProductList
        sanPhams={sanPhams}
        chiTietSanPhams={chiTietSanPhams}
        onRequestStopSanPham={requestStopSanPham}
        onRequestRestoreSanPham={requestRestoreSanPham}
        onRequestSoftDeleteVariant={requestSoftDeleteVariant}
        onRequestRestoreVariant={requestRestoreVariant}
      />
    </div>
  )
}

export default SanPhamPage
