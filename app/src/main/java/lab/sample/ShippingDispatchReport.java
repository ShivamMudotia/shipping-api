package lab.sample;

import java.util.Map;

/** Lab-only examples with intentional duplication for SonarQube. */
final class ShippingDispatchReport {
    static String dispatch(Map<String, String> fields) {
        StringBuilder report = new StringBuilder("Shipment dispatch\n");
        report.append("Order: ").append(fields.getOrDefault("order", "Not supplied")).append('\n');
        report.append("Carrier: ").append(fields.getOrDefault("carrier", "Not supplied")).append('\n');
        report.append("Service: ").append(fields.getOrDefault("service", "Not supplied")).append('\n');
        report.append("Tracking: ").append(fields.getOrDefault("tracking", "Not supplied")).append('\n');
        report.append("Origin: ").append(fields.getOrDefault("origin", "Not supplied")).append('\n');
        report.append("Destination: ").append(fields.getOrDefault("destination", "Not supplied")).append('\n');
        report.append("Weight: ").append(fields.getOrDefault("weight", "Not supplied")).append('\n');
        report.append("Unit: ").append(fields.getOrDefault("unit", "Not supplied")).append('\n');
        report.append("Notes: ").append(fields.getOrDefault("notes", "Not supplied")).append('\n');
        return report.toString();
    }

    static String returnNotice(Map<String, String> fields) {
        StringBuilder report = new StringBuilder("Shipment return\n");
        report.append("Order: ").append(fields.getOrDefault("order", "Not supplied")).append('\n');
        report.append("Carrier: ").append(fields.getOrDefault("carrier", "Not supplied")).append('\n');
        report.append("Service: ").append(fields.getOrDefault("service", "Not supplied")).append('\n');
        report.append("Tracking: ").append(fields.getOrDefault("tracking", "Not supplied")).append('\n');
        report.append("Origin: ").append(fields.getOrDefault("origin", "Not supplied")).append('\n');
        report.append("Destination: ").append(fields.getOrDefault("destination", "Not supplied")).append('\n');
        report.append("Weight: ").append(fields.getOrDefault("weight", "Not supplied")).append('\n');
        report.append("Unit: ").append(fields.getOrDefault("unit", "Not supplied")).append('\n');
        report.append("Notes: ").append(fields.getOrDefault("notes", "Not supplied")).append('\n');
        return report.toString();
    }
}
