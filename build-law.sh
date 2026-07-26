#!/bin/sh
# 编译 yudao-module-law 模块（含依赖模块）
# 注意：必须使用 UTF-8 locale，否则 infra 模块中的中文文件名会导致 javac 报错
cd /home/user/OA
LANG=C.UTF-8 LC_ALL=C.UTF-8 mvn -B -pl yudao-module-law -am compile -DskipTests -Dmaven.test.skip=true "$@"
