-- M0 baseline: proves Flyway runs against the database.
-- The real schema (LLD section 2) arrives in V2__init.sql during milestone M1.
CREATE TABLE IF NOT EXISTS app_info (
  key   text PRIMARY KEY,
  value text NOT NULL
);
INSERT INTO app_info (key, value) VALUES ('schema_baseline', 'M0') ON CONFLICT DO NOTHING;
