#!/bin/sh
# Runs once when the PostgreSQL container is created.
# Creates the read only user the SQL tests connect with. It can read everything and change nothing.
# The password comes from the DB_PASSWORD setting in the .env file.
set -e
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<SQL
CREATE ROLE qa_readonly LOGIN PASSWORD '${QA_READONLY_PASSWORD}';
GRANT pg_read_all_data TO qa_readonly;
SQL