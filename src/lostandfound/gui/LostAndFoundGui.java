package lostandfound.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import lostandfound.exception.DatabaseException;
import lostandfound.exception.ItemNotFoundException;
import lostandfound.model.Claim;
import lostandfound.model.Item;
import lostandfound.model.Person;
import lostandfound.model.items.Accessory;
import lostandfound.model.items.Bag;
import lostandfound.model.items.Clothing;
import lostandfound.model.items.Document;
import lostandfound.model.items.Electronics;
import lostandfound.model.items.Jewellery;
import lostandfound.model.items.Keys;
import lostandfound.model.items.Other;
import lostandfound.service.LostAndFoundBox;

/**
 * The main window of the desktop application (the user interface layer).
 * <p>
 * It has three tabs: <b>Items</b> (a table of all items with buttons to add,
 * edit, claim and remove), <b>Claims</b> (who collected what) and <b>Report</b>
 * (totals and counts). All work is passed to a {@link LostAndFoundBox}, so this
 * class contains no business rules or SQL. Any error is shown in a pop-up
 * instead of crashing the program.
 *
 * @author Osayuki
 * @version 2.0
 */
public class LostAndFoundGui extends JFrame {
    /** Version number for Java serialization (JFrame is Serializable). */
    private static final long serialVersionUID = 1L;

    /** Column headings of the items table. */
    private static final String[] ITEM_COLUMNS = {"ID", "Category", "Name", "Description", "Found by",
            "Date found", "Location", "Status"};
    /** Column headings of the claims table. */
    private static final String[] CLAIM_COLUMNS = {"Claim ID", "Item ID", "Item", "Claimant", "Email", "Claim date"};
    /** The item types the user can choose from when adding an item. */
    private static final String[] ITEM_TYPES = {"Electronics", "Jewellery", "Keys", "Document", "Clothing",
            "Bag", "Accessory", "Other"};

    /** The service that does all the real work (association with the service layer). */
    private transient LostAndFoundBox box;

    /** Data shown in the items table. */
    private DefaultTableModel itemTableModel;
    /** The table of items on the Items tab. */
    private JTable itemTable;
    /** Data shown in the claims table. */
    private DefaultTableModel claimTableModel;
    /** Text area that shows the report. */
    private JTextArea reportArea;
    /** Text box for searching by name. */
    private JTextField searchField;
    /** Status line at the bottom of the window. */
    private JLabel statusLabel;


    /**
     * Builds the window and shows every item in the box.
     *
     * @param box the lost and found box to display and change
     */
    public LostAndFoundGui(LostAndFoundBox box) {
        super("Lost and Found - " + box.getBoxName());
        this.box = box;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createTabs(), BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        add(statusLabel, BorderLayout.SOUTH);

        showItems(box.getAllItems(), "Showing all items");
    }

    // ---------- Building the window ----------

    private JPanel createHeader() {
        JLabel title = new JLabel(box.getBoxName());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        searchField = new JTextField(18);
        searchField.addActionListener(e -> search());

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> search());
        JButton allButton = new JButton("Show all");
        allButton.addActionListener(e -> runSafely(() -> showItems(box.getAllItems(), "Showing all items")));
        JButton unclaimedButton = new JButton("Unclaimed");
        unclaimedButton.addActionListener(e -> runSafely(() -> showItems(box.getUnclaimedItems(), "Showing unclaimed items")));
        JButton overdueButton = new JButton("Overdue");
        overdueButton.addActionListener(e -> runSafely(() -> showItems(box.getOverdueItems(LocalDate.now()), "Showing overdue items")));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(allButton);
        searchPanel.add(unclaimedButton);
        searchPanel.add(overdueButton);

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 4, 12));
        header.add(title, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.EAST);
        return header;
    }

    private JTabbedPane createTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Items", createItemsTab());
        tabs.addTab("Claims", createClaimsTab());
        tabs.addTab("Report", createReportTab());

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1) {
                runSafely(this::refreshClaims);
            } else if (tabs.getSelectedIndex() == 2) {
                runSafely(this::refreshReport);
            }
        });
        return tabs;
    }

    private JPanel createItemsTab() {
        itemTableModel = new DefaultTableModel(ITEM_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemTable = new JTable(itemTableModel);
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemTable.setRowHeight(24);
        itemTable.setAutoCreateRowSorter(true);
        itemTable.getColumnModel().getColumn(0).setMaxWidth(50);
        itemTable.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());

        JButton addButton = new JButton("Add item");
        addButton.addActionListener(e -> runSafely(this::addItem));
        JButton editButton = new JButton("Edit description");
        editButton.addActionListener(e -> runSafely(this::editDescription));
        JButton claimButton = new JButton("Claim item");
        claimButton.addActionListener(e -> runSafely(this::claimItem));
        JButton removeButton = new JButton("Remove item");
        removeButton.addActionListener(e -> runSafely(this::removeItem));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(claimButton);
        buttons.add(removeButton);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(itemTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createClaimsTab() {
        claimTableModel = new DefaultTableModel(CLAIM_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable claimTable = new JTable(claimTableModel);
        claimTable.setRowHeight(24);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(claimTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReportTab() {
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        reportArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        return panel;
    }

    // ---------- Showing data ----------

    private void showItems(List<Item> items, String message) {
        LocalDate today = LocalDate.now();
        itemTableModel.setRowCount(0);

        for (Item item : items) {
            String status;
            if (item.isClaimed()) {
                status = "Claimed";
            } else if (item.isOverdue(today)) {
                status = "Overdue";
            } else {
                status = "Waiting";
            }
            itemTableModel.addRow(new Object[] {item.getId(), item.getCategory(), item.getName(),
                    item.getDescription(), item.getFoundBy(), item.getDateFound(),
                    item.getLocation() != null ? item.getLocation().toString() : "", status});
        }
        statusLabel.setText(message + " (" + items.size() + ")");
    }

    private void refreshItems() {
        showItems(box.getAllItems(), "Showing all items");
    }

    private void refreshClaims() {
        claimTableModel.setRowCount(0);
        for (Claim claim : box.getClaims()) {
            claimTableModel.addRow(new Object[] {claim.getClaimId(), claim.getItem().getId(),
                    claim.getItem().getName(), claim.getClaimant().getName(),
                    claim.getClaimant().getEmail(), claim.getClaimDate()});
        }
    }

    private void refreshReport() {
        LocalDate today = LocalDate.now();
        StringBuilder report = new StringBuilder();
        report.append("Report for ").append(box.getBoxName()).append(" on ").append(today).append("\n\n");
        report.append("Items:                  ").append(box.getItemCount()).append("\n");
        report.append("Unclaimed:              ").append(box.getUnclaimedItems().size()).append("\n");
        report.append("Overdue:                ").append(box.getOverdueItems(today).size()).append("\n");
        report.append("Total jewellery value:  GBP ").append(box.getTotalJewelleryValue()).append("\n");

        Item longest = box.getLongestWaitingItem(today);
        if (longest != null) {
            report.append("Waiting longest:        ").append(longest.getName())
                    .append(" (").append(longest.getDaysWaiting(today)).append(" days)\n");
        }

        report.append("\nItems by category:\n");
        Map<String, Integer> counts = box.countByCategory();
        for (String category : counts.keySet()) {
            report.append("  ").append(category).append(": ").append(counts.get(category)).append("\n");
        }
        reportArea.setText(report.toString());
    }

    private void search() {
        String text = searchField.getText().trim();
        runSafely(() -> showItems(box.searchByName(text), "Search results for \"" + text + "\""));
    }

    // ---------- Button actions ----------

    private void addItem() {
        JComboBox<String> typeBox = new JComboBox<>(ITEM_TYPES);
        int choice = JOptionPane.showConfirmDialog(this, typeBox, "What type of item?",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        String type = (String) typeBox.getSelectedItem();

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField foundByField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextField buildingField = new JTextField();
        JTextField roomField = new JTextField();
        JTextField extra1 = new JTextField();
        JTextField extra2 = new JTextField();
        JTextField extra3 = new JTextField();
        JCheckBox keyringBox = new JCheckBox("On a keyring");

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        addRow(form, "Item id:", idField);
        addRow(form, "Name:", nameField);
        addRow(form, "Description:", descriptionField);
        addRow(form, "Found by:", foundByField);
        addRow(form, "Date found (yyyy-mm-dd):", dateField);
        addRow(form, "Building:", buildingField);
        addRow(form, "Room:", roomField);

        switch (type) {
            case "Electronics" -> {
                addRow(form, "Brand:", extra1);
                addRow(form, "Serial number:", extra2);
            }
            case "Jewellery" -> {
                addRow(form, "Material:", extra1);
                addRow(form, "Estimated value (GBP):", extra2);
            }
            case "Keys" -> {
                addRow(form, "Number of keys:", extra1);
                addRow(form, "", keyringBox);
            }
            case "Document" -> {
                addRow(form, "Document type:", extra1);
                addRow(form, "Owner name:", extra2);
            }
            case "Clothing" -> {
                addRow(form, "Size:", extra1);
                addRow(form, "Colour:", extra2);
            }
            case "Bag" -> {
                addRow(form, "Brand:", extra1);
                addRow(form, "Colour:", extra2);
                addRow(form, "Contents:", extra3);
            }
            case "Accessory" -> {
                addRow(form, "Accessory type:", extra1);
                addRow(form, "Colour:", extra2);
            }
            default -> addRow(form, "What kind of thing is it?", extra1);
        }

        choice = JOptionPane.showConfirmDialog(this, form, "Add " + type,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        int id = readInt(idField, "Item id");
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        String foundBy = foundByField.getText().trim();
        LocalDate dateFound = readDate(dateField);
        String first = extra1.getText().trim();
        String second = extra2.getText().trim();

        Item item = switch (type) {
            case "Electronics" -> new Electronics(id, name, description, foundBy, dateFound, first, second);
            case "Jewellery" -> new Jewellery(id, name, description, foundBy, dateFound, first,
                    readInt(extra2, "Estimated value"));
            case "Keys" -> new Keys(id, name, description, foundBy, dateFound,
                    readInt(extra1, "Number of keys"), keyringBox.isSelected());
            case "Document" -> new Document(id, name, description, foundBy, dateFound, first, second);
            case "Clothing" -> new Clothing(id, name, description, foundBy, dateFound, first, second);
            case "Bag" -> new Bag(id, name, description, foundBy, dateFound, first, second, extra3.getText().trim());
            case "Accessory" -> new Accessory(id, name, description, foundBy, dateFound, first, second);
            default -> new Other(id, name, description, foundBy, dateFound, first);
        };

        if (!buildingField.getText().isBlank()) {
            item.setLocation(buildingField.getText().trim(), roomField.getText().trim());
        }

        box.addItem(item);
        refreshItems();
        statusLabel.setText("Added: " + item.getName());
    }

    private void editDescription() {
        Item item = getSelectedItem();
        if (item == null) {
            return;
        }

        String description = (String) JOptionPane.showInputDialog(this, "New description for " + item.getName() + ":",
                "Edit description", JOptionPane.PLAIN_MESSAGE, null, null, item.getDescription());
        if (description == null) {
            return;
        }

        box.updateDescription(item.getId(), description.trim());
        refreshItems();
        statusLabel.setText("Updated item " + item.getId());
    }

    private void claimItem() {
        Item item = getSelectedItem();
        if (item == null) {
            return;
        }

        JTextField personIdField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        addRow(form, "Person id:", personIdField);
        addRow(form, "Name:", nameField);
        addRow(form, "Email:", emailField);
        addRow(form, "Phone:", phoneField);

        int choice = JOptionPane.showConfirmDialog(this, form, "Claim " + item.getName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        Person claimant = new Person(readInt(personIdField, "Person id"), nameField.getText().trim(),
                emailField.getText().trim(), phoneField.getText().trim());
        Claim claim = box.claimItem(item.getId(), claimant, LocalDate.now());

        refreshItems();
        JOptionPane.showMessageDialog(this, claim.toString(), "Item claimed", JOptionPane.INFORMATION_MESSAGE);
    }

    private void removeItem() {
        Item item = getSelectedItem();
        if (item == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, "Remove " + item.getName() + " (id " + item.getId() + ")?",
                "Remove item", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        box.removeItem(item.getId());
        refreshItems();
        statusLabel.setText("Removed item " + item.getId());
    }

    // ---------- Helpers ----------

    private Item getSelectedItem() {
        int row = itemTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item in the table first.", "No item selected",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int modelRow = itemTable.convertRowIndexToModel(row);
        int id = (Integer) itemTableModel.getValueAt(modelRow, 0);
        return box.findById(id);
    }

    private void addRow(JPanel form, String label, Component field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    private int readInt(JTextField field, String fieldName) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number");
        }
    }

    private LocalDate readDate(JTextField field) {
        try {
            return LocalDate.parse(field.getText().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date must look like 2026-11-23");
        }
    }

    // Runs a button action and shows any problem in a pop-up instead of crashing.
    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (ItemNotFoundException | IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, e.getMessage() + "\n" + e.getCause().getMessage(),
                    "Database problem", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Colours the Status column: green for claimed, red for overdue. */
    private static class StatusRenderer extends DefaultTableCellRenderer {
        /** Version number for Java serialization. */
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                if ("Claimed".equals(value)) {
                    cell.setForeground(new Color(0, 128, 0));
                } else if ("Overdue".equals(value)) {
                    cell.setForeground(new Color(190, 0, 0));
                } else {
                    cell.setForeground(table.getForeground());
                }
            }
            return cell;
        }
    }
}
