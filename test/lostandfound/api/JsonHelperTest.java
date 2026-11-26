package lostandfound.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lostandfound.model.Item;
import lostandfound.model.items.Electronics;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link JsonHelper}, which converts between Java objects and the JSON used by the REST API.
 *
 * @author Osayuki
 * @version 1.0
 */
public class JsonHelperTest {

    /** Creates the test class. */
    public JsonHelperTest() {
    }

    @Test
    void parseReadsTextAndNumbers() {
        Map<String, String> fields = JsonHelper.parse("{\"name\": \"Laptop\", \"id\": 11, \"claimed\": false}");
        assertEquals("Laptop", fields.get("name"));
        assertEquals("11", fields.get("id"));
        assertEquals("false", fields.get("claimed"));
    }

    @Test
    void itemToJsonContainsTheItemFields() {
        Item phone = new Electronics(1, "Phone", "Blue case", "Amara", LocalDate.of(2026, 10, 24), "Samsung", "SN-1");
        String json = JsonHelper.itemToJson(phone);

        assertTrue(json.contains("\"id\": 1"));
        assertTrue(json.contains("\"category\": \"Electronics\""));
        assertTrue(json.contains("\"dateFound\": \"2026-10-24\""));
        assertTrue(json.contains("\"building\": null"));
    }

    @Test
    void quotesInsideTextAreEscaped() {
        Item phone = new Electronics(1, "Phone", "Says \"hi\"", "Amara", LocalDate.of(2026, 10, 24), "Samsung", "SN-1");
        assertTrue(JsonHelper.itemToJson(phone).contains("\"description\": \"Says \\\"hi\\\"\""));
    }

    @Test
    void emptyListBecomesEmptyArray() {
        assertEquals("[]", JsonHelper.itemsToJson(List.of()));
    }

    @Test
    void errorMessageIsWrapped() {
        assertEquals("{\"error\": \"No item with id 9\"}", JsonHelper.error("No item with id 9"));
    }
}
