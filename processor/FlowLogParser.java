package processor;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class FlowLogParser {
    // 5-tuple Record: automatically handles equals() and hashCode() for grouping
    public record Connection(String src, String dst, String srcP, String dstP, String proto) {}

    public static void main(String[] args) throws IOException {
        // Defaults for demo; can be replaced by CLI args
        String file = "flow_logs.txt";
        String fSrc = null, fDst = null, fSrcP = null, fDstP = null;

        parseAndFilter(file, fSrc, fDst, fSrcP, fDstP);
    }

    /**
     * Core function to parse and filter VPC Flow Logs (Version 2)
     */
    public static void parseAndFilter(String path, String fSrc, String fDst, String fSrcP, String fDstP) throws IOException {
        Map<Connection, Long> counts;

        try (var lines = Files.lines(Paths.get(path))) {
            counts = lines.map(line -> line.trim().split("\\s+"))
                // Ensure valid AWS V2 log length and skip header
                .filter(f -> f.length >= 14 && !f[0].equals("version"))
                // Apply combined IP and Port filtering
                .filter(f -> (fSrc == null || f[3].equals(fSrc)) &&
                             (fDst == null || f[4].equals(fDst)) &&
                             (fSrcP == null || f[5].equals(fSrcP)) &&
                             (fDstP == null || f[6].equals(fDstP)))
                // Group by 5-tuple and count occurrences
                .collect(Collectors.groupingBy(
                    f -> new Connection(f[3], f[4], f[5], f[6], f[7]),
                    Collectors.counting()
                ));
        }

        // Write results to result.txt
        try (PrintWriter writer = new PrintWriter("result.txt")) {
            writer.println("Connection (SrcIP:Port -> DstIP:Port | Protocol) | Count");
            counts.forEach((c, count) -> 
                writer.printf("%s:%s -> %s:%s | %s | %d%n", 
                    c.src, c.srcP, c.dst, c.dstP, c.proto, count));
        }
        System.out.println("Processing complete. Results saved to result.txt");
    }
}
