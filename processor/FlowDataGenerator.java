package processor;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class FlowDataGenerator {
    public static void main(String[] args) throws IOException {
        int recordCount = (args.length > 0) ? Integer.parseInt(args[0]) : 1000;
        Random rand = new Random();
        try (FileWriter writer = new FileWriter("flow_logs.txt")) {
            for (int i = 0; i < recordCount; i++) {
                String srcIp = "10.0.0." + rand.nextInt(255);
                String dstIp = "192.168.1." + rand.nextInt(255);
                int srcPort = rand.nextInt(65535);
                int dstPort = 80; 
                int protocol = 6; // TCP
                // Format: version account-id interface-id srcaddr dstaddr srcport dstport protocol packets bytes start end action log-status
                writer.write(String.format("2 123456789010 eni-012345ab %s %s %d %d %d 10 512 1620123456 1620123516 ACCEPT OK%n",
                    srcIp, dstIp, srcPort, dstPort, protocol));
            }
        }
        System.out.println("Generated " + recordCount + " records in flow_logs.txt");
    }
}
