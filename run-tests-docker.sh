#!/bin/bash

# OneColive Test Runner Script
# This script sets up and runs tests in Docker environment

set -e  # Exit on any error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to cleanup Docker resources
cleanup() {
    print_status "Cleaning up Docker resources..."
    docker-compose -f docker-compose.test.yml down -v --remove-orphans 2>/dev/null || true
    docker system prune -f --volumes 2>/dev/null || true
}

# Function to check if Docker is running
check_docker() {
    if ! docker info >/dev/null 2>&1; then
        print_error "Docker is not running. Please start Docker and try again."
        exit 1
    fi
}

# Function to build test images
build_images() {
    print_status "Building test Docker images..."
    docker-compose -f docker-compose.test.yml build --no-cache
}

# Function to run tests
run_tests() {
    print_status "Starting test environment..."
    docker-compose -f docker-compose.test.yml up --abort-on-container-exit --exit-code-from app-test
}

# Function to copy test reports
copy_reports() {
    print_status "Copying test reports..."
    
    # Create reports directory if it doesn't exist
    mkdir -p ./test-reports
    
    # Copy test reports from container
    docker cp onecolive-app-test:/app/target/surefire-reports ./test-reports/ 2>/dev/null || print_warning "Could not copy surefire reports"
    docker cp onecolive-app-test:/app/target/site/jacoco ./test-reports/ 2>/dev/null || print_warning "Could not copy jacoco reports"
    
    if [ -d "./test-reports/surefire-reports" ]; then
        print_success "Test reports copied to ./test-reports/"
    fi
}

# Function to show test results
show_results() {
    print_status "Test Results Summary:"
    
    if [ -d "./test-reports/surefire-reports" ]; then
        local test_files=$(find ./test-reports/surefire-reports -name "*.xml" | wc -l)
        print_success "Found $test_files test result files"
        
        # Count passed and failed tests
        local total_tests=0
        local failed_tests=0
        
        for file in ./test-reports/surefire-reports/TEST-*.xml; do
            if [ -f "$file" ]; then
                local tests=$(grep -o 'tests="[0-9]*"' "$file" | grep -o '[0-9]*' || echo "0")
                local failures=$(grep -o 'failures="[0-9]*"' "$file" | grep -o '[0-9]*' || echo "0")
                local errors=$(grep -o 'errors="[0-9]*"' "$file" | grep -o '[0-9]*' || echo "0")
                
                total_tests=$((total_tests + tests))
                failed_tests=$((failed_tests + failures + errors))
            fi
        done
        
        local passed_tests=$((total_tests - failed_tests))
        
        echo "  Total Tests: $total_tests"
        echo "  Passed: $passed_tests"
        echo "  Failed: $failed_tests"
        
        if [ $failed_tests -eq 0 ]; then
            print_success "All tests passed! 🎉"
        else
            print_error "$failed_tests test(s) failed! ❌"
        fi
    else
        print_warning "No test reports found"
    fi
    
    if [ -d "./test-reports/jacoco" ]; then
        print_success "Code coverage report available at ./test-reports/jacoco/index.html"
    fi
}

# Main execution
main() {
    print_status "OneColive Test Runner Starting..."
    
    # Parse command line arguments
    CLEANUP_ONLY=false
    SKIP_BUILD=false
    
    while [[ $# -gt 0 ]]; do
        case $1 in
            --cleanup-only)
                CLEANUP_ONLY=true
                shift
                ;;
            --skip-build)
                SKIP_BUILD=true
                shift
                ;;
            --help|-h)
                echo "Usage: $0 [OPTIONS]"
                echo "Options:"
                echo "  --cleanup-only    Only cleanup Docker resources and exit"
                echo "  --skip-build      Skip building Docker images"
                echo "  --help, -h        Show this help message"
                exit 0
                ;;
            *)
                print_error "Unknown option: $1"
                exit 1
                ;;
        esac
    done
    
    # Check if Docker is running
    check_docker
    
    # Cleanup first
    cleanup
    
    if [ "$CLEANUP_ONLY" = true ]; then
        print_success "Cleanup completed."
        exit 0
    fi
    
    # Build images if not skipping
    if [ "$SKIP_BUILD" = false ]; then
        build_images
    fi
    
    # Run tests
    if run_tests; then
        print_success "Tests completed successfully!"
        TEST_EXIT_CODE=0
    else
        print_error "Tests failed!"
        TEST_EXIT_CODE=1
    fi
    
    # Copy reports
    copy_reports
    
    # Show results
    show_results
    
    # Cleanup
    cleanup
    
    exit $TEST_EXIT_CODE
}

# Trap to ensure cleanup on script exit
trap cleanup EXIT

# Run main function
main "$@"