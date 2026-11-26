package lostandfound.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import lostandfound.model.items.Electronics;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the validation rules in {@link Person}, {@link Location} and {@link Claim},
 * and for the composition between an {@link Item} and its {@link Location}.
 *
 * @author Osayuki
 * @version 1.0
 */
public class PersonAndClaimTest {

    /** Creates the test class. */
    public PersonAndClaimTest() {
    }

    @Test
    void validPersonKeepsDetails() {
        Person person = new Person(7, "Sam Okoro", "sam@wlv.ac.uk", "07700 900123");
        assertEquals(7, person.getId());
        assertEquals("Sam Okoro", person.getName());
        assertEquals("sam@wlv.ac.uk", person.getEmail());
    }

    @Test
    void personWithBlankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Person(1, " ", "sam@wlv.ac.uk", null));
    }

    @Test
    void personWithInvalidEmailIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Person(1, "Sam", "not-an-email", null));
    }

    @Test
    void phoneCanBeChanged() {
        Person person = new Person(1, "Sam", "sam@wlv.ac.uk", "111");
        person.setPhone("222");
        assertEquals("222", person.getPhone());
    }

    @Test
    void locationNeedsABuilding() {
        assertThrows(IllegalArgumentException.class, () -> new Location("", "Room 1"));
    }

    @Test
    void itemCreatesAndOwnsItsLocation() {
        Item phone = new Electronics(1, "Phone", "Blue", "Amara", LocalDate.of(2026, 10, 1), "Samsung", "SN-1");
        phone.setLocation("Library", "2nd floor");
        assertNotNull(phone.getLocation());
        assertEquals("Library", phone.getLocation().getBuilding());
        assertEquals("2nd floor", phone.getLocation().getRoom());
    }

    @Test
    void claimLinksItemAndPerson() {
        Item phone = new Electronics(1, "Phone", "Blue", "Amara", LocalDate.of(2026, 10, 1), "Samsung", "SN-1");
        Person sam = new Person(1, "Sam", "sam@wlv.ac.uk", null);
        Claim claim = new Claim(5, phone, sam, LocalDate.of(2026, 10, 5));

        assertEquals(5, claim.getClaimId());
        assertSame(phone, claim.getItem());
        assertSame(sam, claim.getClaimant());
        assertEquals(LocalDate.of(2026, 10, 5), claim.getClaimDate());
    }

    @Test
    void claimWithoutAPersonIsRejected() {
        Item phone = new Electronics(1, "Phone", "Blue", "Amara", LocalDate.of(2026, 10, 1), "Samsung", "SN-1");
        assertThrows(IllegalArgumentException.class, () -> new Claim(1, phone, null, LocalDate.of(2026, 10, 5)));
    }
}
