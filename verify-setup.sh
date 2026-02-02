#!/bin/bash

# Verification Script for URL Shortener Setup
# This script verifies that all components are properly configured

set -e

echo "🔍 URL Shortener Setup Verification"
echo "===================================="
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

ERRORS=0

# Function to check file exists
check_file() {
    if [ -f "$1" ]; then
        echo -e "${GREEN}✅ $1 exists${NC}"
    else
        echo -e "${RED}❌ $1 not found${NC}"
        ((ERRORS++))
    fi
}

# Function to check file contains string
check_content() {
    if grep -q "$2" "$1" 2>/dev/null; then
        echo -e "${GREEN}✅ $1 contains '$2'${NC}"
    else
        echo -e "${RED}❌ $1 missing '$2'${NC}"
        ((ERRORS++))
    fi
}

echo "📁 Checking Files..."
echo ""

# Check required files
check_file "docker-compose.yml"
check_file ".env.example"
check_file "startup.sh"
check_file "src/main/resources/db-setup-mysql.sql"
check_file "README.md"
check_file "IMPLEMENTATION.md"

echo ""
echo "🔧 Checking Configuration..."
echo ""

# Check pom.xml for MySQL dependency
check_content "pom.xml" "mysql-connector-j"

# Check application.yaml for MySQL profile
check_content "src/main/resources/application.yaml" "on-profile: mysql"
check_content "src/main/resources/application.yaml" "mysql.cj.jdbc.Driver"

# Check docker-compose.yml structure (Redis only now)
check_content "docker-compose.yml" "redis:"

# Check startup script is executable
if [ -x "startup.sh" ]; then
    echo -e "${GREEN}✅ startup.sh is executable${NC}"
else
    echo -e "${YELLOW}⚠️  startup.sh is not executable (run: chmod +x startup.sh)${NC}"
fi

echo ""
echo "📊 Checking Database Schema..."
echo ""

# Check MySQL schema file
check_content "src/main/resources/db-setup-mysql.sql" "CREATE TABLE IF NOT EXISTS shortened_urls"
check_content "src/main/resources/db-setup-mysql.sql" "AUTO_INCREMENT"
check_content "src/main/resources/db-setup-mysql.sql" "InnoDB"

echo ""
echo "🔍 Checking Docker Configuration..."
echo ""

# Validate docker-compose.yml syntax if docker is available
if command -v docker &> /dev/null; then
    if docker compose version &> /dev/null 2>&1; then
        if docker compose -f docker-compose.yml config > /dev/null 2>&1; then
            echo -e "${GREEN}✅ docker-compose.yml syntax is valid${NC}"
        else
            echo -e "${RED}❌ docker-compose.yml has syntax errors${NC}"
            ((ERRORS++))
        fi
    else
        echo -e "${YELLOW}⚠️  Docker Compose v2 not available${NC}"
    fi
else
    echo -e "${YELLOW}⚠️  Docker is not installed or not in PATH${NC}"
fi

echo ""
echo "📚 Documentation Check..."
echo ""

# Check documentation files exist and have content
for doc in "README.md" "IMPLEMENTATION.md"; do
    if [ -f "$doc" ] && [ -s "$doc" ]; then
        echo -e "${GREEN}✅ $doc exists and has content${NC}"
    else
        echo -e "${RED}❌ $doc is missing or empty${NC}"
        ((ERRORS++))
    fi
done

echo ""
echo "===================================="
echo ""

if [ $ERRORS -eq 0 ]; then
    echo -e "${GREEN}✅ All checks passed!${NC}"
    echo ""
    echo "🚀 Next steps:"
    echo "  1. Ensure MySQL is running locally"
    echo "  2. Start Redis: ./startup.sh start"
    echo "  3. Run application: ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql"
    echo "  4. Test API: curl -X POST http://localhost:8080/api/url/urls -H 'Content-Type: application/json' -d '{\"originalUrl\":\"https://www.google.com\"}'"
    echo ""
else
    echo -e "${RED}❌ Found $ERRORS error(s). Please review the output above.${NC}"
    exit 1
fi
