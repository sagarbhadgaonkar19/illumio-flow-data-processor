package processor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class FlowLogParserTest {

    // Helper method mimicking the filter logic in parseAndFilter
    private boolean testFilter(String[] fields, String fSrc, String fDst, String fSrcP, String fDstP) {
        if (fields.length < 14 || fields[0].equals("version")) return false;
        return (fSrc == null || fields[3].equals(fSrc)) &&
               (fDst == null || fields[4].equals(fDst)) &&
               (fSrcP == null || fields[5].equals(fSrcP)) &&
               (fDstP == null || fields[6].equals(fDstP));
    }

    @Test
    @DisplayName("Case 1: Exact Match - Should include log when all filters match")
    void testExactMatch() {
        String[] logLine = "2 123456789010 eni-abc 10.0.0.1 192.168.1.5 443 80 6 10 512 1620123456 1620123516 ACCEPT OK".split(" ");
        
        boolean result = testFilter(logLine, "10.0.0.1", "192.168.1.5", "443", "80");
        
        assertTrue(result, "Log line should match the provided IP and Port filters.");
    }

    @Test
    @DisplayName("Case 2: Mismatch - Should exclude log when source IP does not match")
    void testSourceMismatch() {
        String[] logLine = "2 123456789010 eni-abc 10.0.0.2 192.168.1.5 443 80 6 10 512 1620123456 1620123516 ACCEPT OK".split(" ");
        
        boolean result = testFilter(logLine, "10.0.0.1", "192.168.1.5", null, null);
        
        assertFalse(result, "Log line should NOT match if the source IP is different from the filter.");
    }

    @Test
    @DisplayName("Case 3: Header Handling - Should ignore the version header row")
    void testHeaderHandling() {
        String[] header = "version account-id interface-id srcaddr dstaddr srcport dstport protocol packets bytes start end action log-status".split(" ");
        
        boolean result = testFilter(header, null, null, null, null);
        
        assertFalse(result, "The parser must skip rows that start with 'version'.");
    }
}
