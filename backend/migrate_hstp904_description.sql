-- Align the description with the product name and image captions in the Torano seed.
UPDATE sanpham
SET mo_ta = REPLACE(mo_ta, 'Mẫu Polo trơn bo kẻ HSTP903', 'Mẫu Polo trơn bo kẻ HSTP904')
WHERE ma_san_pham = 1 AND ten_san_pham = 'Áo polo trơn bo kẻ HSTP904'
  AND mo_ta LIKE '%Mẫu Polo trơn bo kẻ HSTP903%';
