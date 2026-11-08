FROM postgres:14

RUN apt-get update \
  && apt-get install -y --no-install-recommends \
    postgis \
    postgresql-14-postgis-3 \
    postgresql-14-postgis-3-scripts \
  && rm -rf /var/lib/apt/lists/*

COPY init-postgis.sql /docker-entrypoint-initdb.d/10-init-postgis.sql
