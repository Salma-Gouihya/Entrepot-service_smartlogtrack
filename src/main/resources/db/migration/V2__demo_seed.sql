-- Demo seed data (id sequences are BIGSERIAL; explicit ids for readability)

-- Warehouses
INSERT INTO warehouse (id, name) VALUES
  (1, 'Entrepôt Principal'),
  (2, 'Entrepôt Secondaire')
ON CONFLICT DO NOTHING;

-- Halls
INSERT INTO hall (id, name, warehouse_id) VALUES
  (1, 'Hall A', 1),
  (2, 'Hall B', 1),
  (3, 'Hall C', 2)
ON CONFLICT DO NOTHING;

-- Floors
INSERT INTO floor (id, level, hall_id) VALUES
  (1, 1, 1),
  (2, 2, 1),
  (3, 1, 2),
  (4, 1, 3)
ON CONFLICT DO NOTHING;

-- Rows
INSERT INTO row (id, code, floor_id) VALUES
  (1, 'R1', 1),
  (2, 'R2', 1),
  (3, 'R1', 2),
  (4, 'R1', 3),
  (5, 'R2', 3),
  (6, 'R1', 4)
ON CONFLICT DO NOTHING;

-- Slots (available positions)
INSERT INTO slot (id, position_code, supported_size, row_id) VALUES
  (1, 'A1', 'SMALL', 1),
  (2, 'A2', 'SMALL', 1),
  (3, 'B1', 'MEDIUM', 2),
  (4, 'B2', 'MEDIUM', 2),
  (5, 'C1', 'LARGE', 3),
  (6, 'D1', 'EXTRA_LARGE', 4),
  (7, 'E1', 'MEDIUM', 5),
  (8, 'F1', 'SMALL', 6)
ON CONFLICT DO NOTHING;

-- Optional: One parcel example not yet placed (no FK until assigned)
-- INSERT INTO parcel (id, reference, size) VALUES (1, 'COLIS-123', 'MEDIUM') ON CONFLICT DO NOTHING;


