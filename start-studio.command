#!/bin/zsh

PROJECT_DIR="${0:A:h}"
cd "$PROJECT_DIR/companion-client" || exit 1

node server.mjs &
STUDIO_PID=$!

sleep 1
open "http://127.0.0.1:4173/"

echo ""
echo "Verity Ball Studio 已启动。"
echo "关闭这个终端窗口即可停止本地工作室。"
echo ""

wait "$STUDIO_PID"
