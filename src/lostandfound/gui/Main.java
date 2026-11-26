package lostandfound.gui;

import java.time.LocalDate;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import lostandfound.exception.DatabaseException;
import lostandfound.model.items.Electronics;
import lostandfound.model.items.Jewellery;
import lostandfound.model.items.Keys;
import lostandfound.repository.ClaimRepository;
import lostandfound.repository.InMemoryClaimRepository;
import lostandfound.repository.InMemoryItemRepository;
import lostandfound.repository.ItemRepository;
import lostandfound.repository.mysql.MySqlClaimRepository;
import lostandfound.repository.mysql.MySqlItemRepository;
import lostandfound.service.LostAndFoundBox;

/**
 * Starts the Lost and Found desktop application.
 * <p>
 * It builds a {@link LostAndFoundBox} that stores its data in MySQL and opens the
 * {@link LostAndFoundGui} window. If the database cannot be reached (for example
 * when off campus without the VPN), the user can choose to open the app with
 * offline demo data held in memory instead.
 *
 * @author Osayuki
 * @version 2.0
 */
public class Main {

    /** Not used: this class only has static methods. */
    private Main() {
    }

    /**
     * Program entry point. Opens the GUI on the Swing event thread.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // If the system look cannot be loaded, Swing just uses its default look.
        }

        SwingUtilities.invokeLater(() -> {
            LostAndFoundBox box = createBox();
            if (box != null) {
                new LostAndFoundGui(box).setVisible(true);
            }
        });
    }

    /**
     * Creates a box backed by MySQL, or by demo data if the user agrees after a connection failure.
     *
     * @return the box to show, or {@code null} if the user chose to exit
     */
    private static LostAndFoundBox createBox() {
        ItemRepository repository = new MySqlItemRepository();
        ClaimRepository claimRepository = new MySqlClaimRepository(repository);

        try {
            repository.findAll();
            return new LostAndFoundBox("Main Reception", repository, claimRepository);
        } catch (DatabaseException e) {
            int answer = JOptionPane.showConfirmDialog(null,
                    "Could not connect to the MySQL database:\n" + e.getCause().getMessage()
                            + "\n\nOpen the app with offline demo data instead?\n"
                            + "(Nothing will be saved when you close it.)",
                    "Database not available", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (answer == JOptionPane.YES_OPTION) {
                return createDemoBox();
            }
            return null;
        }
    }

    /**
     * Creates an in-memory box with three sample items, used when the database is unavailable.
     *
     * @return a box holding demo data that is not saved anywhere
     */
    private static LostAndFoundBox createDemoBox() {
        LostAndFoundBox box = new LostAndFoundBox("Main Reception (offline demo)",
                new InMemoryItemRepository(), new InMemoryClaimRepository());
        LocalDate today = LocalDate.now();

        Electronics phone = new Electronics(1, "Phone", "Blue case", "Amara", today.minusDays(4), "Samsung", "SN-1");
        phone.setLocation("MI Building", "MI101");
        box.addItem(phone);

        Jewellery ring = new Jewellery(2, "Ring", "Small stone", "Lee", today.minusDays(120), "Silver", 120);
        ring.setLocation("Library", "2nd floor");
        box.addItem(ring);

        box.addItem(new Keys(3, "House keys", "Blue tag", "Tom", today.minusDays(10), 3, true));
        return box;
    }
}
