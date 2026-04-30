#!/bin/bash
# Vibecode Benchmark - All-in-One Runner

set -e

GREEN='\033[0.32m'
YELLOW='\033[0.33m'
RED='\033[0.31m'
NC='\033[0m' # No Color

echo "========================================"
echo "  $GREEN Vibecode Benchmark Suite $NC"
echo "========================================"
echo ""

# Install Maven if not present
if ! command -v mvn &> /dev/null; then
    echo -e "${YELLOW}Installing Maven...${NC}"
    sudo apt-get update && sudo apt-get install -y maven
else
    echo -e "${GREEN}Maven is installed${NC}"
fi

# Ensure Java 17+
if ! java -version 2>&1 | grep -q "17\|18\|19\|20\|21"; then
    echo -e "${RED}Error: Java 17+ required. Please install Java 17 or higher.${NC}"
    exit 1
fi

echo -e "${GREEN}Java version:${NC}"
java -version 2>&1 | head -1
echo ""

# Step 1: Generate classes
echo "----------------------------------------"
echo -e "${YELLOW}Step 1: Generating classes...${NC}"
echo "----------------------------------------"
mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -DskipTests || {
    echo -e "${RED}Generation failed${NC}"
    exit 1
}

echo ""

# Step 2: Clean build
echo "----------------------------------------"
echo -e "${YELLOW}Step 2: Clean build...${NC}"
echo "----------------------------------------"
time mvn clean

echo ""

# Step 3: Compile
echo "----------------------------------------"
echo -e "${YELLOW}Step 3: Compile...${NC}"
echo "----------------------------------------"
time mvn compile

echo ""

# Step 4: Run tests
echo "----------------------------------------"
echo -e "${YELLOW}Step 4: Run tests...${NC}"
echo "----------------------------------------"
time mvn test

echo ""
echo "========================================"
echo -e "${GREEN}  $NCAll done! Check target/surefire-reports for details."
echo "========================================"
