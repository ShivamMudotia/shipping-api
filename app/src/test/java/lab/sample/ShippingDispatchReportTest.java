package lab.sample;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ShippingDispatchReportTest {
    @Test
    void includesProvidedFieldsAndLabelsMissingFields() {
        assertEquals(8, ShippingDispatchReport.sampleBatchSize());

        Map<String, String> fields = Map.of("order", "example-123");

        assertEquals("Shipment dispatch", ShippingDispatchReport.dispatch(fields).lines().findFirst().orElseThrow());
        assertEquals("Order: example-123", ShippingDispatchReport.dispatch(fields).lines().skip(1).findFirst().orElseThrow());

        String result = ShippingReturnReport.returnNotice(fields);
        assertEquals("Shipment return", result.lines().findFirst().orElseThrow());
        assertEquals("Carrier: Not supplied", result.lines().skip(2).findFirst().orElseThrow());
    }
}
