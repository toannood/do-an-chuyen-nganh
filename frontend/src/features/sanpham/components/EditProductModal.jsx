import { useState, useEffect } from 'react'
import { sanPhamApi } from '../sanPhamApi'

function EditProductModal({
  isOpen,
  product,
  danhMucs,
  onClose,
  onSave,
  loading,
}) {
  const [tenSanPham, setTenSanPham] = useState('')
  const [maDanhMuc, setMaDanhMuc] = useState('')
  const [thuongHieu, setThuongHieu] = useState('TORANO')
  const [tinhTrang, setTinhTrang] = useState('DANG_BAN')
  const [moTa, setMoTa] = useState('')
  const [hinhAnhUrls, setHinhAnhUrls] = useState([])
  const [manualImageUrl, setManualImageUrl] = useState('')
  const [uploadingImage, setUploadingImage] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')

  useEffect(() => {
    if (product && isOpen) {
      setTenSanPham(product.tenSanPham || '')
      setMaDanhMuc(product.maDanhMuc ? String(product.maDanhMuc) : '')
      setThuongHieu(product.thuongHieu || 'TORANO')
      setTinhTrang(product.tinhTrang || 'DANG_BAN')
      setMoTa(product.moTa || '')
      setHinhAnhUrls(Array.isArray(product.hinhAnh) ? [...product.hinhAnh] : [])
      setManualImageUrl('')
      setErrorMessage('')
    }
  }, [product, isOpen])

  if (!isOpen || !product) return null

  const handleRemoveImage = (indexToRemove) => {
    setHinhAnhUrls((prev) => prev.filter((_, idx) => idx !== indexToRemove))
  }

  const handleAddManualUrl = () => {
    const trimmed = manualImageUrl.trim()
    if (!trimmed) return
    setHinhAnhUrls((prev) => [...prev, trimmed])
    setManualImageUrl('')
  }

  const handleUploadFiles = async (event) => {
    const files = event.target.files
    if (!files || files.length === 0) return
    setUploadingImage(true)
    setErrorMessage('')
    try {
      const response = await sanPhamApi.uploadImages(files)
      const uploadedUrls = response.data || []
      setHinhAnhUrls((prev) => [...prev, ...uploadedUrls])
    } catch (err) {
      setErrorMessage(err.message || 'Tải ảnh lên thất bại')
    } finally {
      setUploadingImage(false)
      event.target.value = ''
    }
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    if (!tenSanPham.trim()) {
      setErrorMessage('Tên sản phẩm không được để trống')
      return
    }
    if (!maDanhMuc) {
      setErrorMessage('Vui lòng chọn danh mục cho sản phẩm')
      return
    }

    const payload = {
      tenSanPham: tenSanPham.trim(),
      maDanhMuc: Number(maDanhMuc),
      thuongHieu: thuongHieu.trim() || 'TORANO',
      tinhTrang,
      moTa: moTa.trim(),
      hinhAnh: hinhAnhUrls,
    }

    onSave(product.maSanPham, payload)
  }

  return (
    <div className="sp-modal-overlay" onClick={onClose} role="dialog" aria-modal="true">
      <div className="sp-modal-container" onClick={(e) => e.stopPropagation()}>
        <div className="sp-modal-header">
          <div className="sp-modal-title-group">
            <span className="sp-modal-badge">SỬA SẢN PHẨM</span>
            <h3>CHỈNH SỬA SẢN PHẨM #{product.maSanPham}</h3>
          </div>
          <button
            type="button"
            className="sp-modal-close-btn"
            onClick={onClose}
            aria-label="Đóng"
          >
            ×
          </button>
        </div>

        <form onSubmit={handleSubmit} className="sp-modal-form">
          <div className="sp-modal-body">
            {errorMessage && (
              <div className="sp-alert sp-alert-error">{errorMessage}</div>
            )}

            <div className="sp-field">
              <label>TÊN SẢN PHẨM *</label>
              <input
                type="text"
                value={tenSanPham}
                onChange={(e) => setTenSanPham(e.target.value)}
                placeholder="Nhập tên sản phẩm..."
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
                  placeholder="TORANO"
                />
              </div>
            </div>

            <div className="sp-field">
              <label>TÌNH TRẠNG KINH DOANH</label>
              <select
                value={tinhTrang}
                onChange={(e) => setTinhTrang(e.target.value)}
              >
                <option value="DANG_BAN">Đang bán</option>
                <option value="NGUNG_KINH_DOANH">Ngừng kinh doanh</option>
              </select>
            </div>

            <div className="sp-field">
              <label>MÔ TẢ SẢN PHẨM</label>
              <textarea
                rows={3}
                value={moTa}
                onChange={(e) => setMoTa(e.target.value)}
                placeholder="Nhập mô tả sản phẩm..."
              />
            </div>

            <div className="sp-field">
              <label>QUẢN LÝ HÌNH ẢNH SẢN PHẨM</label>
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
                  placeholder="Dán link ảnh trực tiếp..."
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
                      <img src={url} alt={`Ảnh ${idx + 1}`} />
                      <button
                        type="button"
                        onClick={() => handleRemoveImage(idx)}
                        title="Xóa ảnh này"
                      >
                        ×
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>

          <div className="sp-modal-footer">
            <button
              type="button"
              className="btn-modal-cancel"
              onClick={onClose}
              disabled={loading}
            >
              HỦY BỎ
            </button>
            <button
              type="submit"
              className="btn-modal-submit"
              disabled={loading || uploadingImage}
            >
              {loading ? 'ĐANG LƯU THAY ĐỔI...' : 'LƯU THAY ĐỔI'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default EditProductModal
