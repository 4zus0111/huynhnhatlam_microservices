-- Sample data for rental_db (fake, for local development only).
-- Load property_db_sample.sql first: contracts reference its room ids.
--   psql -U "$POSTGRES_USER" -d rental_db -f database/rental_db_sample.sql
-- Safe to run again: existing rows are skipped.

INSERT INTO tenants (id, full_name, phone, email, date_of_birth, gender, id_number, permanent_address, occupation,
                     emergency_contact_name, emergency_contact_phone, emergency_contact_relation)
VALUES
  ('d0000000-0000-0000-0000-000000000001', 'Nguyen Van An',   '0901000001', 'an@example.com',   '2001-03-12', 'MALE',   '079300000001', 'Soc Trang',  'Sinh vien',   'Nguyen Van Bao',  '0911000001', 'Cha'),
  ('d0000000-0000-0000-0000-000000000002', 'Tran Thi Binh',   '0901000002', 'binh@example.com', '2000-07-25', 'FEMALE', '079300000002', 'Vinh Long',  'Sinh vien',   'Tran Van Cuong',  '0911000002', 'Cha'),
  ('d0000000-0000-0000-0000-000000000003', 'Le Hoang Cuong',  '0901000003', NULL,               '1995-11-02', 'MALE',   '079300000003', 'Ca Mau',     'Ky su',       'Le Thi Dao',      '0911000003', 'Me'),
  ('d0000000-0000-0000-0000-000000000004', 'Pham Minh Dung',  '0901000004', 'dung@example.com', '1998-01-30', 'OTHER',  '079300000004', 'Can Tho',    'Thiet ke',    NULL,              NULL,         NULL),
  ('d0000000-0000-0000-0000-000000000005', 'Vo Thi Em',       '0901000005', 'em@example.com',   '1999-09-18', 'FEMALE', '079300000005', 'Bac Lieu',   'Nhan vien',   'Vo Van Phuc',     '0911000005', 'Anh'),
  ('d0000000-0000-0000-0000-000000000006', 'Dang Quoc Phong', '0901000006', NULL,               '1992-05-05', 'MALE',   '079300000006', 'Hau Giang',  'Tai xe',      NULL,              NULL,         NULL)
ON CONFLICT DO NOTHING;

-- Three ACTIVE contracts on the OCCUPIED rooms, one DRAFT on an AVAILABLE room, one TERMINATED.
INSERT INTO contracts (id, contract_no, room_id, property_id, room_code, property_name, property_address,
                       primary_tenant_id, start_date, end_date, monthly_rent, deposit_amount,
                       initial_electric_index, initial_water_index, status, terms)
VALUES
  ('e0000000-0000-0000-0000-000000000001', 'HD-202601-0001', 'a0000001-0000-0000-0000-000000000101',
   '11111111-1111-1111-1111-111111111111', 'P101', 'Nha tro Hoa Mai', '12 Nguyen Van Cu',
   'd0000000-0000-0000-0000-000000000001', '2026-01-01', '2026-12-31', 1800000, 1800000, 120, 30, 'ACTIVE', 'Khong nuoi thu cung'),
  ('e0000000-0000-0000-0000-000000000002', 'HD-202602-0002', 'a0000001-0000-0000-0000-000000000102',
   '11111111-1111-1111-1111-111111111111', 'P102', 'Nha tro Hoa Mai', '12 Nguyen Van Cu',
   'd0000000-0000-0000-0000-000000000002', '2026-02-01', '2027-01-31', 2000000, 2000000, 80, 22, 'ACTIVE', NULL),
  ('e0000000-0000-0000-0000-000000000003', 'HD-202603-0003', 'b0000002-0000-0000-0000-000000000101',
   '22222222-2222-2222-2222-222222222222', 'P101', 'Nha tro Binh Minh', '45 Hung Vuong',
   'd0000000-0000-0000-0000-000000000003', '2026-03-01', '2027-02-28', 1700000, 1700000, 200, 55, 'ACTIVE', NULL),
  ('e0000000-0000-0000-0000-000000000004', 'HD-202612-0004', 'a0000001-0000-0000-0000-000000000103',
   '11111111-1111-1111-1111-111111111111', 'P103', 'Nha tro Hoa Mai', '12 Nguyen Van Cu',
   'd0000000-0000-0000-0000-000000000004', '2027-01-01', '2027-12-31', 1600000, 1600000, 0, 0, 'DRAFT', 'Cho ky hop dong'),
  ('e0000000-0000-0000-0000-000000000005', 'HD-202501-0005', 'a0000001-0000-0000-0000-000000000201',
   '11111111-1111-1111-1111-111111111111', 'P201', 'Nha tro Hoa Mai', '12 Nguyen Van Cu',
   'd0000000-0000-0000-0000-000000000005', '2025-01-01', '2025-12-31', 2300000, 2300000, 300, 90, 'TERMINATED', 'Tra phong som')
ON CONFLICT DO NOTHING;

SELECT setval('contract_no_seq', GREATEST((SELECT last_value FROM contract_no_seq), 5));
