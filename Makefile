# ============================================
# DAYO ERP - Comandos rapidos
# Uso: make <comando>
# ============================================

.PHONY: help up up-dev up-prod down logs restart rebuild clean db-shell backend-logs frontend-logs status

help: ## Muestra esta ayuda
	@echo "Comandos disponibles:"
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-20s\033[0m %s\n", $$1, $$2}'

up: up-dev ## Alias de up-dev

up-dev: ## Levanta el stack en modo desarrollo
	docker compose --env-file .env.dev -f docker-compose.yml -f docker-compose.dev.yml up --build

up-dev-d: ## Levanta el stack en modo desarrollo (detached)
	docker compose --env-file .env.dev -f docker-compose.yml -f docker-compose.dev.yml up -d --build

up-prod: ## Levanta el stack en modo produccion (detached)
	docker compose --env-file .env.prod -f docker-compose.yml -f docker-compose.prod.yml up -d --build

down: ## Detiene todo manteniendo datos
	docker compose down

clean: ## Detiene todo y BORRA volumenes (cuidado: borra la BD)
	docker compose down -v

logs: ## Logs en vivo de todos los servicios
	docker compose logs -f

backend-logs: ## Logs solo del backend
	docker compose logs -f backend

frontend-logs: ## Logs solo del frontend
	docker compose logs -f frontend

restart: ## Reinicia todos los servicios
	docker compose restart

rebuild: ## Reconstruye todas las imagenes desde cero
	docker compose build --no-cache

db-shell: ## Entra al shell de PostgreSQL
	docker exec -it dayo-postgres psql -U dayo_user -d dayo_erp

status: ## Estado de los contenedores
	docker compose ps

health: ## Verifica el endpoint de health
	@curl -s http://localhost/api/health | head -c 500 || echo "Backend no responde"
	@echo ""
