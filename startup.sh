#!/bin/bash

# URL Shortener Startup Script
# This script starts the required services and the application

set -e

echo "🚀 Starting URL Shortener Application"
echo "======================================"

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Function to check if Docker is running
check_docker() {
    if ! docker info > /dev/null 2>&1; then
        echo -e "${RED}❌ Docker is not running. Please start Docker first.${NC}"
        exit 1
    fi
    echo -e "${GREEN}✅ Docker is running${NC}"
}

# Function to start Docker services
start_services() {
    echo -e "${YELLOW}📦 Starting MySQL and Redis...${NC}"
    docker-compose up -d mysql redis

    echo -e "${YELLOW}⏳ Waiting for services to be ready...${NC}"

    # Wait for MySQL
    until docker-compose exec -T mysql mysqladmin ping -h localhost -u root -prootpassword --silent > /dev/null 2>&1; do
        echo -e "${YELLOW}   Waiting for MySQL...${NC}"
        sleep 2
    done
    echo -e "${GREEN}✅ MySQL is ready${NC}"

    # Wait for Redis
    until docker-compose exec -T redis redis-cli ping > /dev/null 2>&1; do
        echo -e "${YELLOW}   Waiting for Redis...${NC}"
        sleep 2
    done
    echo -e "${GREEN}✅ Redis is ready${NC}"
}

# Function to stop services
stop_services() {
    echo -e "${YELLOW}🛑 Stopping services...${NC}"
    docker-compose down
    echo -e "${GREEN}✅ Services stopped${NC}"
}

# Main script
case "$1" in
    start)
        check_docker
        start_services
        echo ""
        echo -e "${GREEN}🎉 All services are ready!${NC}"
        echo ""
        echo "Next steps:"
        echo "  1. Run the application with MySQL profile:"
        echo "     ./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql"
        echo ""
        echo "  2. Or build and run:"
        echo "     ./mvnw clean package"
        echo "     java -jar target/urlshort-0.0.1-SNAPSHOT.jar --spring.profiles.active=mysql"
        echo ""
        echo "Useful commands:"
        echo "  - Check service status: docker-compose ps"
        echo "  - View logs: docker-compose logs -f"
        echo "  - Connect to MySQL: docker-compose exec mysql mysql -u urlshort -pchangeme urlshortdb"
        echo "  - Connect to Redis: docker-compose exec redis redis-cli"
        ;;
    stop)
        stop_services
        ;;
    restart)
        stop_services
        sleep 2
        check_docker
        start_services
        ;;
    status)
        docker-compose ps
        ;;
    logs)
        docker-compose logs -f
        ;;
    clean)
        echo -e "${YELLOW}🧹 Cleaning up (this will delete all data!)${NC}"
        read -p "Are you sure? (yes/no): " confirm
        if [ "$confirm" = "yes" ]; then
            docker-compose down -v
            echo -e "${GREEN}✅ All services and volumes removed${NC}"
        else
            echo "Cancelled."
        fi
        ;;
    *)
        echo "Usage: $0 {start|stop|restart|status|logs|clean}"
        echo ""
        echo "Commands:"
        echo "  start   - Start Redis container"
        echo "  stop    - Stop all containers"
        echo "  restart - Restart all containers"
        echo "  status  - Show container status"
        echo "  logs    - Follow container logs"
        echo "  clean   - Stop containers and remove volumes (DELETES ALL DATA)"
        exit 1
        ;;
esac
