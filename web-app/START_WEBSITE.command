#!/bin/zsh

# Digital Printing Website Launcher
# Double-click this file on macOS to start the local demo website.

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
PUBLIC_DIR="$PROJECT_DIR/public"
DATABASE_DIR="$PROJECT_DIR/database"
LOG_FILE="$DATABASE_DIR/php-server.log"
PID_FILE="$DATABASE_DIR/.php-server.pid"
URL_FILE="$DATABASE_DIR/.php-server.url"
XAMPP_PHP="/Applications/XAMPP/xamppfiles/bin/php"

# Unique local port range for this workspace copy.
PORT_START=8088
PORT_END=8090

echo "=============================================================="
echo " Digital Printing Order and Costing System - Website Launcher"
echo "=============================================================="
echo "Project folder: $PROJECT_DIR"
echo

if [[ ! -d "$PUBLIC_DIR" ]]; then
    echo "ERROR: The public website folder was not found:"
    echo "       $PUBLIC_DIR"
    echo
    read -r "?Press Enter to close..."
    exit 1
fi

# The XAMPP control panel does not need to open for this prototype.
# We only use the PHP program inside XAMPP. The database is SQLite,
# so Apache and MySQL do not need to be started for the website demo.
if [[ -x "$XAMPP_PHP" ]]; then
    PHP_BIN="$XAMPP_PHP"
elif command -v php >/dev/null 2>&1; then
    PHP_BIN="$(command -v php)"
else
    echo "ERROR: PHP was not found."
    echo "Install XAMPP or make sure php is available on PATH."
    echo
    read -r "?Press Enter to close..."
    exit 1
fi

echo "Using PHP: $PHP_BIN"
echo "Opening the XAMPP control panel for convenience."
echo "Note: Apache/MySQL still do not need to be started for this web demo."
echo

if [[ "${PRINTING_WEBSITE_NO_XAMPP:-0}" != "1" ]]; then
    if [[ -d "/Applications/XAMPP/manager-osx.app" ]]; then
        open "/Applications/XAMPP/manager-osx.app" >/dev/null 2>&1 ||             echo "Warning: XAMPP control panel could not be opened automatically."
    else
        echo "Warning: XAMPP control panel was not found at /Applications/XAMPP/manager-osx.app."
    fi
fi

mkdir -p "$DATABASE_DIR"

find_existing_printing_server() {
    local port page_content
    for port in $(seq "$PORT_START" "$PORT_END"); do
        if lsof -nP -iTCP:$port -sTCP:LISTEN >/dev/null 2>&1; then
            page_content="$(curl -fs --max-time 1 "http://127.0.0.1:$port/" 2>/dev/null | head -c 20000)"
            if echo "$page_content" | grep -q "Digital Printing"; then
                echo "http://127.0.0.1:$port"
                return 0
            fi
        fi
    done
    return 1
}

EXISTING_URL=""
if [[ "${PRINTING_WEBSITE_FORCE_NEW:-0}" != "1" ]]; then
    EXISTING_URL="$(find_existing_printing_server)"
fi

if [[ -n "$EXISTING_URL" ]]; then
    echo "The printing website is already running at:"
    echo "  $EXISTING_URL"
    echo
    if [[ "${PRINTING_WEBSITE_NO_BROWSER:-0}" != "1" ]]; then
        open "$EXISTING_URL"
        echo "Browser opened. This launcher can now be closed."
    else
        echo "Browser auto-open is disabled for this test run."
    fi
    exit 0
fi

PORT=""
for candidate in $(seq "$PORT_START" "$PORT_END"); do
    if ! lsof -nP -iTCP:$candidate -sTCP:LISTEN >/dev/null 2>&1; then
        PORT="$candidate"
        break
    fi
done

if [[ -z "$PORT" ]]; then
    echo "ERROR: Ports $PORT_START to $PORT_END are all busy."
    echo "Close another local server, then try again."
    echo
    read -r "?Press Enter to close..."
    exit 1
fi

URL="http://127.0.0.1:$PORT"

echo "Starting local website server..."
echo "URL: $URL"
echo "Log: $LOG_FILE"
echo

"$PHP_BIN" -S "127.0.0.1:$PORT" -t "$PUBLIC_DIR" > "$LOG_FILE" 2>&1 &
SERVER_PID=$!
echo "$SERVER_PID" > "$PID_FILE"
echo "$URL" > "$URL_FILE"

READY=0
for attempt in {1..10}; do
    if curl -fs --max-time 1 "$URL" >/dev/null 2>&1; then
        READY=1
        break
    fi
    if ! kill -0 "$SERVER_PID" 2>/dev/null; then
        break
    fi
    sleep 1
done

if [[ "$READY" != "1" ]]; then
    echo "ERROR: The website server did not start correctly."
    echo "Recent server log:"
    tail -20 "$LOG_FILE" 2>/dev/null || true
    rm -f "$PID_FILE" "$URL_FILE"
    echo
    read -r "?Press Enter to close..."
    exit 1
fi

cleanup() {
    if [[ -n "${SERVER_PID:-}" ]] && kill -0 "$SERVER_PID" 2>/dev/null; then
        kill "$SERVER_PID" 2>/dev/null
    fi
    rm -f "$PID_FILE" "$URL_FILE"
}

trap 'cleanup; exit 0' INT TERM
trap cleanup EXIT

if [[ "${PRINTING_WEBSITE_NO_BROWSER:-0}" != "1" ]]; then
    open "$URL"
fi

echo "Website is running."
echo "Open this address if the browser did not open automatically:"
echo "  $URL"
echo
echo "Demo accounts:"
echo "  Admin: owner   / admin123"
echo "  Staff: staff01 / staff123"
echo
echo "IMPORTANT: Keep this window open while using the website."
echo "Press Ctrl+C here when you want to stop the website."
echo

wait "$SERVER_PID"
