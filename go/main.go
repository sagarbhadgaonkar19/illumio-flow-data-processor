package main

import (
	"bufio"
	"fmt"
	"os"
	"strings"
)

func main() {
	if len(os.Args) < 4 {
		fmt.Println("Usage: ./illumio-flow-data-processor-go <file_path> <srcIP> <dstIP>")
		return
	}

	filePath := os.Args[1]
	filterSrcIP := os.Args[2]
	filterDstIP := os.Args[3]

	if err := filterFlowLogs(filePath, filterSrcIP, filterDstIP); err != nil {
		fmt.Fprintf(os.Stderr, "Error processing logs: %v\n", err)
		os.Exit(1)
	}
}

/**
 * filterFlowLogs streams the file and prints rows matching the IP filters.
 * Using bufio.Scanner ensures 20 MB files are handled with minimal memory.
 */
func filterFlowLogs(path, fSrc, fDst string) error {
	file, err := os.Open(path)
	if err != nil {
		return err
	}
	defer file.Close()

	fmt.Printf("--- Filtering Logs for Src: %s and Dst: %s ---\n", fSrc, fDst)

	scanner := bufio.NewScanner(file)
	for scanner.Scan() {
		line := scanner.Text()
		fields := strings.Fields(line)

		// AWS VPC Flow Log Version 2 default format has 14 fields.
		// Field indices: srcaddr (3), dstaddr (4)
		if len(fields) < 14 || fields[0] == "version" {
			continue
		}

		srcAddr := fields[3]
		dstAddr := fields[4]

		// Apply the Source and Destination IP filter
		if srcAddr == fSrc && dstAddr == fDst {
			fmt.Println(line)
		}
	}

	return scanner.Err()
}
