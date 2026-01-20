# Illumio Assignment:
# Date: 15 jan 2026 
# Author: Sagar Bhadgaonkar
=====================

# Functional Requirements: 
- Write a golang program that can parse file containing flow log data and filter rows based on source IP address, destination IP address.
- Provide documentation as well as test cases.

# Reference: 
https://docs.aws.amazon.com/vpc/latest/userguide/flow-logs-records-examples.html

# Requirements:
- Input file is a plain text (ascii) file
- The file size can be up to 20 MB
- The IP addresses are IPv4 only

# Extensions: 
- Add support for filtering based on source and destination ports
- Store counts for connections. A connection is represented by a 5 tuple ( (source IP address, source port, destination IP address, destination port, transport protocol)

# Non Functional Requirements: N/A - out of scope!

# Use the native binary for your daily development and personal use on your Mac—it is significantly faster.

# Use the Docker image for CI/CD pipelines, sharing with teammates who don't have Go, or deploying to a server

# Requirements
1. Docker installed on your machine.
2. (Optional) Java 17+ or Go 1.21+ if running locally without Docker.

# Build the Image: Multi Stage
docker build -t illumio-flow-data-processor .

Imp: Run chmod +x entrypoint.sh on your local machine.
# Build the Image:
docker build -t illumio-flow-data-processor .

# Manually create the files as empty ASCII text files so Docker recognizes them as files during the mount:
touch flow_logs.txt result.txt


# Now you can use a simple flag to switch languages:
1. Go: 
docker run --rm \
  -e PARSER=go \
  -v $(pwd)/flow_logs.txt:/app/flow_logs.txt \
  -v $(pwd)/result.txt:/app/result.txt \
  illumio-flow-data-processor flow_logs.txt 10.0.0.1 192.168.1.5

# View the generated logs
# First, see what IPs were actually generated in your flow_logs.txt:
>  head -n 5 flow_logs.txt
>  grep "10.0.0.1 192.168.1.5" flow_logs.txt


2. Java: 
docker run --rm \
  -v $(pwd)/flow_logs.txt:/app/flow_logs.txt \
  -v $(pwd)/result.txt:/app/result.txt \
  illumio-flow-data-processor


# Since the container is isolated, the result.txt stays inside it. To see it on your local machine, add the volume mount flag
# To view the generated result.txt on your local machine, mount your current directory as a volume.

==================
1. We track unique connections by grouping them into a 5-tuple key.
2. Buffered reading to process files line-by-line, ensuring that 20MB files are processed with a very small memory footprint. 
==================
