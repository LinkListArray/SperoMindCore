#!/bin/bash

# SperoMind 后端测试执行脚本
# 用于执行单元测试、集成测试和生成测试报告

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 打印带颜色的消息
print_message() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_header() {
    echo -e "${BLUE}================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}================================${NC}"
}

# 检查Java和Maven
check_prerequisites() {
    print_header "检查环境依赖"
    
    # 检查Java版本
    if command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | head -n 1 | awk -F '"' '{print $2}')
        print_message "Java版本: $JAVA_VERSION"
    else
        print_error "Java未安装，请先安装Java 21+"
        exit 1
    fi
    
    # 检查Maven版本
    if command -v mvn &> /dev/null; then
        MVN_VERSION=$(mvn -version | head -n 1 | awk '{print $3}')
        print_message "Maven版本: $MVN_VERSION"
    else
        print_error "Maven未安装，请先安装Maven 3.8+"
        exit 1
    fi
}

# 启动测试数据库
start_test_database() {
    print_header "启动测试数据库"
    
    # 检查Docker是否运行
    if ! docker info &> /dev/null; then
        print_warning "Docker未运行，请确保MySQL和Redis可用"
        return 0
    fi
    
    # 启动测试用的MySQL和Redis
    print_message "启动测试数据库容器..."
    docker-compose -f docker-compose.dev.yml up -d mysql redis
    
    # 等待数据库启动
    print_message "等待数据库启动..."
    sleep 10
    
    # 检查数据库连接
    if docker-compose -f docker-compose.dev.yml exec mysql mysqladmin ping -h localhost --silent; then
        print_message "MySQL连接成功"
    else
        print_error "MySQL连接失败"
        exit 1
    fi
    
    if docker-compose -f docker-compose.dev.yml exec redis redis-cli ping | grep -q PONG; then
        print_message "Redis连接成功"
    else
        print_error "Redis连接失败"
        exit 1
    fi
}

# 编译项目
compile_project() {
    print_header "编译项目"
    
    print_message "清理并编译项目..."
    mvn clean compile -q
    
    if [ $? -eq 0 ]; then
        print_message "项目编译成功"
    else
        print_error "项目编译失败"
        exit 1
    fi
}

# 运行单元测试
run_unit_tests() {
    print_header "运行单元测试"
    
    print_message "执行所有单元测试..."
    mvn test -q
    
    if [ $? -eq 0 ]; then
        print_message "单元测试执行成功"
    else
        print_error "单元测试执行失败"
        exit 1
    fi
}

# 运行集成测试
run_integration_tests() {
    print_header "运行集成测试"
    
    print_message "执行集成测试..."
    mvn test -P integration -q
    
    if [ $? -eq 0 ]; then
        print_message "集成测试执行成功"
    else
        print_error "集成测试执行失败"
        exit 1
    fi
}

# 生成测试报告
generate_test_report() {
    print_header "生成测试报告"
    
    print_message "生成Surefire测试报告..."
    mvn surefire-report:report -q
    
    print_message "生成JaCoCo代码覆盖率报告..."
    mvn jacoco:report -q
    
    print_message "测试报告已生成:"
    print_message "- Surefire报告: target/site/surefire-report.html"
    print_message "- JaCoCo覆盖率报告: target/site/jacoco/index.html"
}

# 运行特定模块测试
run_module_tests() {
    local module=$1
    print_header "运行 $module 模块测试"
    
    print_message "执行 $module 模块测试..."
    mvn test -pl $module -q
    
    if [ $? -eq 0 ]; then
        print_message "$module 模块测试执行成功"
    else
        print_error "$module 模块测试执行失败"
        exit 1
    fi
}

# 运行性能测试
run_performance_tests() {
    print_header "运行性能测试"
    
    print_message "执行JMH性能测试..."
    mvn test -P performance -q
    
    if [ $? -eq 0 ]; then
        print_message "性能测试执行成功"
    else
        print_warning "性能测试执行失败或跳过"
    fi
}

# 清理测试环境
cleanup() {
    print_header "清理测试环境"
    
    print_message "停止测试数据库容器..."
    docker-compose -f docker-compose.dev.yml down
    
    print_message "清理测试数据..."
    mvn clean -q
    
    print_message "环境清理完成"
}

# 显示帮助信息
show_help() {
    echo "SperoMind 后端测试执行脚本"
    echo ""
    echo "用法: $0 [选项]"
    echo ""
    echo "选项:"
    echo "  -h, --help              显示帮助信息"
    echo "  -u, --unit              只运行单元测试"
    echo "  -i, --integration       只运行集成测试"
    echo "  -m, --module MODULE     运行指定模块测试"
    echo "  -p, --performance       运行性能测试"
    echo "  -r, --report            只生成测试报告"
    echo "  -c, --cleanup           清理测试环境"
    echo "  --all                   运行所有测试（默认）"
    echo ""
    echo "示例:"
    echo "  $0                      运行所有测试"
    echo "  $0 -u                   只运行单元测试"
    echo "  $0 -m speromind-auth    运行auth模块测试"
    echo "  $0 -c                   清理测试环境"
}

# 主函数
main() {
    local run_all=true
    local run_unit=false
    local run_integration=false
    local run_module=false
    local module_name=""
    local run_performance=false
    local generate_report_only=false
    local cleanup_only=false
    
    # 解析命令行参数
    while [[ $# -gt 0 ]]; do
        case $1 in
            -h|--help)
                show_help
                exit 0
                ;;
            -u|--unit)
                run_all=false
                run_unit=true
                shift
                ;;
            -i|--integration)
                run_all=false
                run_integration=true
                shift
                ;;
            -m|--module)
                run_all=false
                run_module=true
                module_name="$2"
                shift 2
                ;;
            -p|--performance)
                run_performance=true
                shift
                ;;
            -r|--report)
                generate_report_only=true
                shift
                ;;
            -c|--cleanup)
                cleanup_only=true
                shift
                ;;
            --all)
                run_all=true
                shift
                ;;
            *)
                print_error "未知选项: $1"
                show_help
                exit 1
                ;;
        esac
    done
    
    # 执行相应操作
    if [ "$cleanup_only" = true ]; then
        cleanup
        exit 0
    fi
    
    if [ "$generate_report_only" = true ]; then
        generate_test_report
        exit 0
    fi
    
    # 检查环境
    check_prerequisites
    
    # 启动测试数据库
    start_test_database
    
    # 编译项目
    compile_project
    
    # 运行测试
    if [ "$run_all" = true ]; then
        run_unit_tests
        run_integration_tests
        run_performance_tests
    elif [ "$run_unit" = true ]; then
        run_unit_tests
    elif [ "$run_integration" = true ]; then
        run_integration_tests
    elif [ "$run_module" = true ]; then
        if [ -z "$module_name" ]; then
            print_error "请指定模块名称"
            exit 1
        fi
        run_module_tests "$module_name"
    elif [ "$run_performance" = true ]; then
        run_performance_tests
    fi
    
    # 生成测试报告
    generate_test_report
    
    print_header "测试执行完成"
    print_message "所有测试已成功执行！"
    print_message "请查看测试报告了解详细信息。"
}

# 捕获中断信号
trap cleanup EXIT

# 执行主函数
main "$@"
