#! /usr/bin/env bash

run(){
    for file in /docker-entrypoint-initdb.d/"$1"/*.sql; do
        PGPASSWORD="0" psql -U postgres -d portal -f "$file"
    done
}

run ddl
run dml
