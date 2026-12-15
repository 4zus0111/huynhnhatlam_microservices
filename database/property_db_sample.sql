-- Sample data for property_db (fake, for local development only).
-- Run after the service has started once (Flyway creates the tables):
--   psql -U "$POSTGRES_USER" -d property_db -f database/property_db_sample.sql
-- Safe to run again: existing rows are skipped.

INSERT INTO properties (id, code, name, address, ward, district, province, description,
                        electricity_unit_price, water_unit_price)
VALUES
  ('11111111-1111-1111-1111-111111111111', 'NT01', 'Nha tro Hoa Mai',
   '12 Nguyen Van Cu', 'An Hoa', 'Ninh Kieu', 'Can Tho', 'Gan truong dai hoc, co cho xe rong', 3500, 15000),
  ('22222222-2222-2222-2222-222222222222', 'NT02', 'Nha tro Binh Minh',
   '45 Hung Vuong', 'Tan An', 'Ninh Kieu', 'Can Tho', 'Khu yen tinh, co camera an ninh', 3800, 18000)
ON CONFLICT DO NOTHING;

INSERT INTO amenities (id, name)
VALUES
  ('c0000000-0000-0000-0000-000000000001', 'Dieu hoa'),
  ('c0000000-0000-0000-0000-000000000002', 'Nong lanh'),
  ('c0000000-0000-0000-0000-000000000003', 'Tu lanh'),
  ('c0000000-0000-0000-0000-000000000004', 'Giuong'),
  ('c0000000-0000-0000-0000-000000000005', 'Tu quan ao'),
  ('c0000000-0000-0000-0000-000000000006', 'Ban lam viec'),
  ('c0000000-0000-0000-0000-000000000007', 'Ban cong'),
  ('c0000000-0000-0000-0000-000000000008', 'Wifi')
ON CONFLICT DO NOTHING;

-- status: OCCUPIED rooms are the ones used by ACTIVE contracts in rental_db_sample.sql
INSERT INTO rooms (id, property_id, code, floor, area_m2, base_price, deposit_default,
                   max_occupants, status, description)
VALUES
  ('a0000001-0000-0000-0000-000000000101', '11111111-1111-1111-1111-111111111111', 'P101', 1, 20.0, 1800000, 1800000, 2, 'OCCUPIED',    'Phong tang tret'),
  ('a0000001-0000-0000-0000-000000000102', '11111111-1111-1111-1111-111111111111', 'P102', 1, 22.0, 2000000, 2000000, 3, 'OCCUPIED',    'Phong co cua so lon'),
  ('a0000001-0000-0000-0000-000000000103', '11111111-1111-1111-1111-111111111111', 'P103', 1, 18.0, 1600000, 1600000, 2, 'AVAILABLE',   'Phong nho gon'),
  ('a0000001-0000-0000-0000-000000000201', '11111111-1111-1111-1111-111111111111', 'P201', 2, 25.0, 2300000, 2300000, 3, 'AVAILABLE',   'Phong co ban cong'),
  ('a0000001-0000-0000-0000-000000000202', '11111111-1111-1111-1111-111111111111', 'P202', 2, 25.0, 2300000, 2300000, 3, 'MAINTENANCE', 'Dang sua may lanh'),
  ('a0000001-0000-0000-0000-000000000203', '11111111-1111-1111-1111-111111111111', 'P203', 2, 20.0, 1900000, 1900000, 2, 'AVAILABLE',   NULL),
  ('b0000002-0000-0000-0000-000000000101', '22222222-2222-2222-2222-222222222222', 'P101', 1, 18.0, 1700000, 1700000, 2, 'OCCUPIED',    NULL),
  ('b0000002-0000-0000-0000-000000000102', '22222222-2222-2222-2222-222222222222', 'P102', 1, 21.0, 2100000, 2100000, 3, 'AVAILABLE',   NULL),
  ('b0000002-0000-0000-0000-000000000201', '22222222-2222-2222-2222-222222222222', 'P201', 2, 24.0, 2400000, 2400000, 4, 'AVAILABLE',   'Phong gia dinh'),
  ('b0000002-0000-0000-0000-000000000202', '22222222-2222-2222-2222-222222222222', 'P202', 2, 16.0, 1500000, 1500000, 1, 'AVAILABLE',   'Phong don')
ON CONFLICT DO NOTHING;

INSERT INTO room_amenities (room_id, amenity_id)
SELECT r.id, a.id
FROM rooms r
JOIN amenities a ON a.name IN ('Giuong', 'Tu quan ao', 'Wifi')
WHERE r.deleted_at IS NULL
ON CONFLICT DO NOTHING;

INSERT INTO room_amenities (room_id, amenity_id)
SELECT r.id, a.id
FROM rooms r
JOIN amenities a ON a.name IN ('Dieu hoa', 'Nong lanh')
WHERE r.deleted_at IS NULL AND r.base_price >= 2000000
ON CONFLICT DO NOTHING;
