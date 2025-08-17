#!/usr/bin/env bash
# wait-for-it.sh: Wait for a service to be available
# Usage: ./wait-for-it.sh host:port [-t timeout] [-- command args]

set -e

HOST=""
PORT=""
TIMEOUT=15
STRICT=0
CHILD=0
QUIET=0

# Process arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        *:* )
        hostport=(${1//:/ })
        HOST=${hostport[0]}
        PORT=${hostport[1]}
        shift 1
        ;;
        -t)
        TIMEOUT="$2"
        if [[ $TIMEOUT == "" ]]; then break; fi
        shift 2
        ;;
        -s | --strict)
        STRICT=1
        shift 1
        ;;
        -q | --quiet)
        QUIET=1
        shift 1
        ;;
        --)
        shift
        break
        ;;
        --help)
        echo "Usage: $0 host:port [-t timeout] [-s] [-q] [-- command args]"
        echo "  -t TIMEOUT: Timeout in seconds, zero for no timeout"
        echo "  -s | --strict: Only execute subcommand if the test succeeds"
        echo "  -q | --quiet: Don't output any status messages"
        exit 0
        ;;
        *)
        echo "Unknown argument: $1"
        exit 1
        ;;
    esac
done

if [[ "$HOST" == "" || "$PORT" == "" ]]; then
    echo "Error: you need to provide a host and port to test."
    exit 1
fi

wait_for() {
    if [[ $TIMEOUT -gt 0 ]]; then
        echo "Waiting $TIMEOUT seconds for $HOST:$PORT"
    else
        echo "Waiting for $HOST:$PORT without a timeout"
    fi
    
    start_ts=$(date +%s)
    while :
    do
        if [[ $QUIET -ne 1 ]]; then
            echo "Checking $HOST:$PORT..."
        fi
        
        (echo > /dev/tcp/$HOST/$PORT) >/dev/null 2>&1
        result=$?
        
        if [[ $result -eq 0 ]]; then
            end_ts=$(date +%s)
            if [[ $QUIET -ne 1 ]]; then
                echo "$HOST:$PORT is available after $((end_ts - start_ts)) seconds"
            fi
            break
        fi
        
        if [[ $TIMEOUT -gt 0 ]]; then
            end_ts=$(date +%s)
            if [[ $((end_ts - start_ts)) -ge $TIMEOUT ]]; then
                echo "Timeout occurred after waiting $TIMEOUT seconds for $HOST:$PORT"
                exit 1
            fi
        fi
        
        sleep 1
    done
    return $result
}

wait_for

if [[ $# -gt 0 ]]; then
    if [[ $STRICT -eq 1 ]]; then
        exec "$@"
    else
        exec "$@" &
        CHILD=$!
        wait $CHILD
        RESULT=$?
        exit $RESULT
    fi
fi