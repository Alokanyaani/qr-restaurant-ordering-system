# Database design
Schema: `backend/src/main/resources/db/migration/V1__schema.sql` (copy in `database/schema.sql`).
Key rules: unique `(restaurant_id, table_number)`; unique `qr_identifier`; unique `session_token_hash`; `order_items` store name and price snapshots; payments carry unique `transaction_id` and `idempotency_key`; `combined_bill_orders.active_order_key` is a generated column with a unique index so one order can sit in only one active combined bill.
