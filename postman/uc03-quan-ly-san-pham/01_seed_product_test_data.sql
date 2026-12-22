SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM `hinhanh` WHERE `ma_san_pham` IN (9301) OR `ma_san_pham` IN (SELECT `ma_san_pham` FROM (SELECT `ma_san_pham` FROM `sanpham` WHERE `ten_san_pham` LIKE '%[UC03-TEST]%') AS tmp_sp);
DELETE FROM `chitietsanpham` WHERE `id` IN (9301) OR `ma_san_pham` IN (9301);
DELETE FROM `chitietsanpham` WHERE `ma_san_pham` IN (SELECT `ma_san_pham` FROM (SELECT `ma_san_pham` FROM `sanpham` WHERE `ten_san_pham` LIKE '%[UC03-TEST]%') AS tmp_sp2);
DELETE FROM `sanpham` WHERE `ma_san_pham` IN (9301) OR `ten_san_pham` LIKE '%[UC03-TEST]%';
DELETE FROM `danhmuc` WHERE `ma_danh_muc` = 9301;
DELETE FROM `mau` WHERE `ma_mau` = 9301;
DELETE FROM `kichthuoc` WHERE `ma_kich_thuoc` = 9301;

DELETE FROM `taikhoan` WHERE `ma_tai_khoan` = 9300;

INSERT INTO `taikhoan` (`ma_tai_khoan`, `email`, `mat_khau`, `loai_tai_khoan`)
SELECT 9300, 'admin@torano.vn', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'QUAN_TRI'
WHERE NOT EXISTS (SELECT 1 FROM `taikhoan` WHERE `email` = 'admin@torano.vn');

UPDATE `taikhoan`
SET `mat_khau` = '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.',
    `loai_tai_khoan` = 'QUAN_TRI'
WHERE `email` = 'admin@torano.vn';

INSERT INTO `taikhoan` (`ma_tai_khoan`, `email`, `mat_khau`, `loai_tai_khoan`)
SELECT 9010, 'hocq@gmail.com', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'NGUOI_DUNG'
WHERE NOT EXISTS (SELECT 1 FROM `taikhoan` WHERE `email` = 'hocq@gmail.com');

UPDATE `taikhoan`
SET `mat_khau` = '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.',
    `loai_tai_khoan` = 'NGUOI_DUNG'
WHERE `email` = 'hocq@gmail.com';

INSERT INTO `danhmuc` (`ma_danh_muc`, `ten_danh_muc`)
VALUES
  (9301, 'Áo Polo UC03 Test')
ON DUPLICATE KEY UPDATE
  `ten_danh_muc` = VALUES(`ten_danh_muc`);

INSERT INTO `mau` (`ma_mau`, `ten_mau`)
VALUES
  (9301, 'Đen UC03')
ON DUPLICATE KEY UPDATE
  `ten_mau` = VALUES(`ten_mau`);

INSERT INTO `kichthuoc` (`ma_kich_thuoc`, `ten_kich_thuoc`)
VALUES
  (9301, 'XL-UC03')
ON DUPLICATE KEY UPDATE
  `ten_kich_thuoc` = VALUES(`ten_kich_thuoc`);

INSERT INTO `sanpham` (`ma_san_pham`, `ten_san_pham`, `thuong_hieu`, `mo_ta`, `tinh_trang`, `ma_danh_muc`)
VALUES
  (9301, 'Áo Polo Basic Test [UC03-SEED]', 'TORANO', 'Sản phẩm mẫu dùng cho kiểm thử UC03 Quản lý sản phẩm', 'DANG_BAN', 9301)
ON DUPLICATE KEY UPDATE
  `ten_san_pham` = VALUES(`ten_san_pham`),
  `thuong_hieu` = VALUES(`thuong_hieu`),
  `mo_ta` = VALUES(`mo_ta`),
  `tinh_trang` = VALUES(`tinh_trang`),
  `ma_danh_muc` = VALUES(`ma_danh_muc`);

INSERT INTO `hinhanh` (`ten_anh`, `duong_dan`, `ma_san_pham`)
VALUES
  ('Áo Polo Basic Test [UC03-SEED]', 'https://placehold.co/400x400/111111/ffffff?text=UC03+Seed', 9301);

INSERT INTO `chitietsanpham` (`id`, `ma_san_pham`, `ma_mau`, `ma_kich_thuoc`, `so_luong_ton`, `don_gia`, `tinh_trang`)
VALUES
  (9301, 9301, 9301, 9301, 50, 399000.00, 'DANG_BAN')
ON DUPLICATE KEY UPDATE
  `ma_san_pham` = VALUES(`ma_san_pham`),
  `ma_mau` = VALUES(`ma_mau`),
  `ma_kich_thuoc` = VALUES(`ma_kich_thuoc`),
  `so_luong_ton` = VALUES(`so_luong_ton`),
  `don_gia` = VALUES(`don_gia`),
  `tinh_trang` = VALUES(`tinh_trang`);

SET FOREIGN_KEY_CHECKS = 1;
