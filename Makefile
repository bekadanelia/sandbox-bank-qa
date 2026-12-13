.DEFAULT_GOAL := help
.PHONY: help up down test api ui sql bug-demo playwright report

MVN = mvn --batch-mode --no-transfer-progress --file tests/pom.xml

help: ## Show the commands
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | sed -E 's/:.*## /\t/' | expand -t 12

up: ## Start the bank
	docker compose up -d --build --wait

down: ## Stop the bank and forget all data
	docker compose down

test: ## Run every Java test (API, concurrency, UI, SQL)
	$(MVN) test

api: ## Run the API tests
	$(MVN) test -Dgroups=api

ui: ## Run the Selenium tests
	$(MVN) test -Dgroups=ui

sql: ## Run the SQL checks
	$(MVN) test -Dgroups=sql

bug-demo: ## Restart the bank with the race bug on and show that the concurrency test fails
	SANDBOX_FAULTS=NO_ROW_LOCK docker compose up -d --build --wait
	-$(MVN) test -Dtest=DoubleConversionTest
	docker compose up -d --build --wait

playwright: ## Run the Playwright TypeScript tests
	cd playwright && npm ci && npx playwright test

report: ## Open the Allure report
	$(MVN) allure:serve