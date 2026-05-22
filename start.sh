#!/bin/bash

cleanup() {
    echo "Shutting down services..."
    nginx -s stop 2>/dev/null || true
    mysqladmin -u root -proot123456 shutdown 2>/dev/null || true
    redis-cli shutdown 2>/dev/null || true
    kill $(jobs -p) 2>/dev/null || true
    exit 0
}

trap cleanup SIGTERM SIGINT

echo "=== Starting Leave System ==="

mkdir -p /var/run/mysqld /var/log/supervisor
chown mysql:mysql /var/run/mysqld

echo "Starting MySQL..."
mysqld --user=mysql --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci &

for i in $(seq 1 60); do
    if mysqladmin ping -u root -proot123456 2>/dev/null; then
        echo "MySQL is ready!"
        break
    fi
    if [ "$i" -eq 60 ]; then
        echo "MySQL failed to start!"
        exit 1
    fi
    sleep 2
done

echo "Starting Redis..."
redis-server &

for i in $(seq 1 30); do
    if redis-cli ping > /dev/null 2>&1; then
        echo "Redis is ready!"
        break
    fi
    sleep 1
done

echo "Starting Backend..."
cd /app/backend
java -Djava.security.egd=file:/dev/./urandom \
     -jar target/leave-system.jar &

for i in $(seq 1 90); do
    if curl -s http://localhost:8080 > /dev/null 2>&1; then
        echo "Backend is ready!"
        break
    fi
    if [ "$i" -eq 90 ]; then
        echo "Backend failed to start!"
        exit 1
    fi
    sleep 2
done

echo "Starting Nginx..."
nginx -g "daemon off;" &

echo "=== All services started ==="
echo "Frontend: http://localhost:80"
echo "Backend:  http://localhost:8080"
echo "MySQL:    localhost:3306"
echo "Redis:    localhost:6379"

wait -n
