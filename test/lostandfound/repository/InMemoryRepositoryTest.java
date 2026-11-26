package lostandfound.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import lostandfound.exception.ItemNotFoundException;
import lostandfound.model.Claim;
import lostandfound.model.Item;
import lostandfound.model.Person;
import lostandfound.model.items.Keys;
import lostandfound.model.items.Other;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the CRUD behaviour of {@link InMemoryItemRepository} and {@link InMemoryClaimRepository}.
 *
 * @author Osayuki
 * @version 1.0
 */
public class InMemoryRepositoryTest {
    /** The item store under test, recreated before every test. */
    private InMemoryItemRepository items;
    /** A sample item that is already stored. */
    private Item keys;

    /** Creates the test class. */
    public InMemoryRepositoryTest() {
    }

    @BeforeEach
    void setUp() {
        items = new InMemoryItemRepository();
        keys = new Keys(1, "House keys", "Blue tag", "Amara", LocalDate.of(2026, 10, 1), 3, true);
        items.add(keys);
    }

    @Test
    void addThenFindById() {
        assertSame(keys, items.findById(1));
    }

    @Test
    void findMissingIdReturnsNull() {
        assertNull(items.findById(42));
    }

    @Test
    void addingSameIdTwiceIsRejected() {
        Item copy = new Other(1, "Umbrella", "Black", "Lee", LocalDate.of(2026, 10, 2), "Umbrella");
        assertThrows(IllegalArgumentException.class, () -> items.add(copy));
    }

    @Test
    void updatingUnknownItemThrows() {
        Item stranger = new Other(9, "Umbrella", "Black", "Lee", LocalDate.of(2026, 10, 2), "Umbrella");
        assertThrows(ItemNotFoundException.class, () -> items.update(stranger));
    }

    @Test
    void deleteReturnsTrueOnlyWhenSomethingWasRemoved() {
        assertTrue(items.delete(1));
        assertFalse(items.delete(1));
        assertEquals(0, items.findAll().size());
    }

    @Test
    void findAllReturnsACopy() {
        List<Item> list = items.findAll();
        list.clear();
        assertEquals(1, items.findAll().size());
    }

    @Test
    void claimIdsCountUpFromOne() {
        InMemoryClaimRepository claims = new InMemoryClaimRepository();
        assertEquals(1, claims.nextClaimId());

        Person sam = new Person(1, "Sam", "sam@wlv.ac.uk", null);
        claims.add(new Claim(claims.nextClaimId(), keys, sam, LocalDate.of(2026, 10, 3)));

        assertEquals(2, claims.nextClaimId());
        assertEquals(1, claims.findAll().size());
    }
}
