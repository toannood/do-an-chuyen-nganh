SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM `chitietdonhang` WHERE `ma_don_hang` IN (9002) OR `chi_tiet_san_pham_id` IN (9001, 9002, 9003, 9004);
DELETE FROM `donhang` WHERE `ma_don_hang` IN (9002) OR `ma_khach_hang` IN (9001, 9002);
DELETE FROM `chitietgiohang` WHERE `ma_gio_hang` IN (9001, 9002, 9010);
DELETE FROM `giohang` WHERE `ma_gio_hang` IN (9001, 9002);
DELETE FROM `diachi` WHERE `ma_dia_chi` IN (9002);
DELETE FROM `khachhang` WHERE `ma_khach_hang` IN (9001, 9002);
DELETE FROM `taikhoan` WHERE `ma_tai_khoan` IN (9001, 9002);
DELETE FROM `chitietsanpham` WHERE `id` IN (9001, 9002, 9003, 9004);
DELETE FROM `sanpham` WHERE `ma_san_pham` IN (9001, 9002, 9003, 9004);
DELETE FROM `danhmuc` WHERE `ma_danh_muc` = 9001;
DELETE FROM `mau` WHERE `ma_mau` = 9001;
DELETE FROM `kichthuoc` WHERE `ma_kich_thuoc` = 9001;
DELETE FROM `phuongthucvanchuyen` WHERE `ma_phuong_thuc_van_chuyen` = 9001;
DELETE FROM `phuongthucthanhtoan` WHERE `ma_phuong_thuc_thanh_toan` IN (9001, 9002);
DELETE FROM `giamgia` WHERE `ma_giam_gia` IN (9001, 9002, 9003);

INSERT INTO `taikhoan` (`ma_tai_khoan`, `email`, `mat_khau`, `loai_tai_khoan`)
VALUES
  (9010, 'hocq@gmail.com', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'NGUOI_DUNG'),
  (5, 'hoangnam.hn@gmail.com', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'NGUOI_DUNG'),
  (8, 'thanhhang.pham@gmail.com', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', 'NGUOI_DUNG')
ON DUPLICATE KEY UPDATE
  `email` = VALUES(`email`),
  `mat_khau` = VALUES(`mat_khau`),
  `loai_tai_khoan` = VALUES(`loai_tai_khoan`);

INSERT INTO `khachhang` (`ma_khach_hang`, `ten_khach_hang`, `email`, `so_dien_thoai`, `ngay_sinh`, `ma_tai_khoan`)
VALUES
  (9010, 'Hồ Cảnh Quý', 'hocq@gmail.com', '0987111222', '2004-01-01', 9010)
ON DUPLICATE KEY UPDATE
  `ten_khach_hang` = VALUES(`ten_khach_hang`),
  `email` = VALUES(`email`),
  `so_dien_thoai` = VALUES(`so_dien_thoai`),
  `ma_tai_khoan` = VALUES(`ma_tai_khoan`);

INSERT INTO `giohang` (`ma_gio_hang`, `ma_khach_hang`, `tong_tien`)
VALUES
  (9010, 9010, 718400.00)
ON DUPLICATE KEY UPDATE
  `ma_khach_hang` = VALUES(`ma_khach_hang`),
  `tong_tien` = VALUES(`tong_tien`);

INSERT INTO `chitietgiohang` (`id`, `ma_gio_hang`, `chi_tiet_san_pham_id`, `so_luong_mua`)
VALUES
  (9010, 9010, 1, 2)
ON DUPLICATE KEY UPDATE
  `chi_tiet_san_pham_id` = VALUES(`chi_tiet_san_pham_id`),
  `so_luong_mua` = VALUES(`so_luong_mua`);

DELETE ctg FROM `chitietgiohang` ctg
JOIN `giohang` gh ON gh.`ma_gio_hang` = ctg.`ma_gio_hang`
JOIN `khachhang` kh ON kh.`ma_khach_hang` = gh.`ma_khach_hang`
WHERE kh.`ma_tai_khoan` = 8;

UPDATE `giohang` gh
JOIN `khachhang` kh ON kh.`ma_khach_hang` = gh.`ma_khach_hang`
SET gh.`tong_tien` = 0.00
WHERE kh.`ma_tai_khoan` = 8;

UPDATE `chitietsanpham` SET `don_gia` = 449000.00, `so_luong_ton` = 80, `tinh_trang` = 'DANG_BAN' WHERE `id` = 1;
UPDATE `chitietsanpham` SET `don_gia` = 449000.00, `so_luong_ton` = 11, `tinh_trang` = 'DANG_BAN' WHERE `id` = 409;
UPDATE `chitietsanpham` SET `so_luong_ton` = 0, `tinh_trang` = 'DANG_BAN' WHERE `id` = 25;
UPDATE `chitietsanpham` SET `don_gia` = 650000.00, `so_luong_ton` = 2, `tinh_trang` = 'DANG_BAN' WHERE `id` = 51;
UPDATE `chitietsanpham` SET `don_gia` = 650000.00, `so_luong_ton` = 1, `tinh_trang` = 'DANG_BAN' WHERE `id` = 53;

UPDATE `khuyenmai`
SET `ngay_bat_dau` = '2026-05-01 00:00:00', `ngay_ket_thuc` = '2027-12-31 23:59:59'
WHERE `ma_khuyen_mai` = 1;

INSERT INTO `phuongthucvanchuyen` (`ma_phuong_thuc_van_chuyen`, `ten_phuong_thuc_van_chuyen`, `phi_van_chuyen`)
VALUES
  (1, 'Giao hàng tiêu chuẩn (2-4 ngày)', 30000.00),
  (2, 'Giao hàng hỏa tốc nội thành (2-4 giờ)', 50000.00),
  (3, 'Giao hàng tiết kiệm ViettelPost (3-5 ngày)', 25000.00)
ON DUPLICATE KEY UPDATE
  `phi_van_chuyen` = VALUES(`phi_van_chuyen`);

INSERT INTO `phuongthucthanhtoan` (`ma_phuong_thuc_thanh_toan`, `ten_phuong_thuc_thanh_toan`)
VALUES
  (1, 'Thanh toán khi nhận hàng (COD)'),
  (2, 'Chuyển khoản Ngân hàng (VietQR)'),
  (3, 'Ví điện tử VNPAY'),
  (4, 'Thẻ Quốc Tế (Visa / Mastercard)')
ON DUPLICATE KEY UPDATE
  `ten_phuong_thuc_thanh_toan` = VALUES(`ten_phuong_thuc_thanh_toan`);

INSERT INTO `giamgia` (`ma_giam_gia`, `ma_code`, `gia_tri_giam`, `loai_hinh_giam_gia`, `so_luong`, `don_hang_toi_thieu`, `ngay_bat_dau`, `ngay_ket_thuc`)
VALUES
  (2, 'TORANO50K', 50000.00, 'GIA_TRI', 100, 400000.00, '2026-01-01 00:00:00', '2027-12-31 23:59:59'),
  (7, 'TORANOGIAMGIA50', 50.00, 'PHAN_TRAM', 0, 600000.00, '2026-01-01 00:00:00', '2027-12-31 23:59:59'),
  (8, 'TORANO2027', 20000.00, 'GIA_TRI', 100, 200000.00, '2027-01-01 00:00:00', '2027-12-31 23:59:59'),
  (9, 'TORANOHETHAN', 20000.00, 'GIA_TRI', 100, 200000.00, '2026-01-01 00:00:00', '2026-10-31 23:59:59')
ON DUPLICATE KEY UPDATE
  `ma_code` = VALUES(`ma_code`),
  `gia_tri_giam` = VALUES(`gia_tri_giam`),
  `loai_hinh_giam_gia` = VALUES(`loai_hinh_giam_gia`),
  `so_luong` = VALUES(`so_luong`),
  `don_hang_toi_thieu` = VALUES(`don_hang_toi_thieu`),
  `ngay_bat_dau` = VALUES(`ngay_bat_dau`),
  `ngay_ket_thuc` = VALUES(`ngay_ket_thuc`);

SET FOREIGN_KEY_CHECKS = 1;
