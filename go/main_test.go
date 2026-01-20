package main

import (
	"strings"
	"testing"
)

/**
 * TestFilterLogic verifies that our IP filtering logic correctly identifies matches.
 * It simulates the VPC Flow Log Version 2 format.
 */
func TestFilterLogic(t *testing.T) {
	// Sample data matching AWS VPC Flow Log V2 format
	// version account eni srcaddr dstaddr srcport dstport proto ...
	validLine := "2 123456789010 eni-abc 10.0.0.1 192.168.1.5 443 80 6 10 512 1620123456 1620123516 ACCEPT OK"
	mismatchLine := "2 123456789010 eni-abc 10.0.0.2 192.168.1.5 443 80 6 10 512 1620123456 1620123516 ACCEPT OK"
	headerLine := "version account-id interface-id srcaddr dstaddr srcport dstport protocol packets bytes start end action log-status"

	tests := []struct {
		name     string
		line     string
		filterS  string
		filterD  string
		expected bool
	}{
		{
			name:     "Case 1: Exact Match",
			line:     validLine,
			filterS:  "10.0.0.1",
			filterD:  "192.168.1.5",
			expected: true,
		},
		{
			name:     "Case 2: Source IP Mismatch",
			line:     mismatchLine,
			filterS:  "10.0.0.1",
			filterD:  "192.168.1.5",
			expected: false,
		},
		{
			name:     "Case 3: Header Row Handling",
			line:     headerLine,
			filterS:  "10.0.0.1",
			filterD:  "192.168.1.5",
			expected: false,
		},
	}

	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			fields := strings.Fields(tt.line)

			// Logic extracted from main parser
			isMatch := false
			if len(fields) >= 14 && fields[0] != "version" {
				srcAddr := fields[3]
				dstAddr := fields[4]
				if srcAddr == tt.filterS && dstAddr == tt.filterD {
					isMatch = true
				}
			}

			if isMatch != tt.expected {
				t.Errorf("expected match %v, got %v", tt.expected, isMatch)
			}
		})
	}
}
