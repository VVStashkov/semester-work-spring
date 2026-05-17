-- liquibase formatted sql

-- changeset stashkov:2026-05-17--02-pg-trgm-extension-create
CREATE EXTENSION IF NOT EXISTS pg_trgm SCHEMA public;

CREATE INDEX IF NOT EXISTS idx_clubs_name_trgm ON clubs USING gist (name public.gist_trgm_ops);