#!/bin/sh
# Always generate fresh flow log data first
java processor.FlowDataGenerator 1000

if [ "$PARSER" = "go" ]; then
    echo "Using Go Parser..."
    # "$@" forwards all arguments passed to 'docker run' to the binary
    ./illumio-flow-data-processor-go "$@"
else
    echo "Using Java Parser (Default)..."
    java processor.FlowLogParser flow_logs.txt
fi
