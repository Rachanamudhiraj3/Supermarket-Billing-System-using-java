package javaproject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SupermarketBillingGUI extends JFrame {

    ArrayList<Item> itemList = new ArrayList<>();
    final double CARRY_BAG_COST = 2.0;
    final double DISCOUNT_PERCENT = 0.15;

    DefaultTableModel tableModel;

    JTextField nameField, qtyField, priceField;
    JCheckBox carryBagCheck;
    JLabel totalLabel;

    public SupermarketBillingGUI() {

        setTitle("Supermarket Billing System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ===================== TABLE =====================
        tableModel = new DefaultTableModel(new String[]{"Name", "Qty", "Price", "Total"}, 0);
        JTable table = new JTable(tableModel);
        JScrollPane tablePane = new JScrollPane(table);

        // ===================== INPUT PANEL =====================
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        nameField = new JTextField();
        qtyField = new JTextField();
        priceField = new JTextField();
        carryBagCheck = new JCheckBox("Add Carry Bag (₹2)");

        inputPanel.add(new JLabel("Item Name:"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(qtyField);

        inputPanel.add(new JLabel("Price per Unit:"));
        inputPanel.add(priceField);

        // add an empty label so grid stays neat
        inputPanel.add(new JLabel(""));
        inputPanel.add(carryBagCheck);

        // ===================== BUTTONS PANEL =====================
        JButton addBtn = new JButton("Add Item");
        JButton returnBtn = new JButton("Return Item");
        JButton billBtn = new JButton("Generate Bill");

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        buttonPanel.add(addBtn);
        buttonPanel.add(returnBtn);
        buttonPanel.add(billBtn);

        // ===================== TOTAL PANEL =====================
        totalLabel = new JLabel("Total: ₹0.0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel totalPanel = new JPanel();
        totalPanel.add(totalLabel);

        // ===================== FRAME LAYOUT (Final Correct Version) =====================
        setLayout(new BorderLayout());

        add(inputPanel, BorderLayout.NORTH);
        add(tablePane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.EAST); // Right side
        add(totalPanel, BorderLayout.SOUTH); // Bottom

        // ===================== BUTTON ACTIONS =====================

        // Add Item
        addBtn.addActionListener(e -> addItem());

        // Return Item
        returnBtn.addActionListener(e -> returnItem());

        // Show Bill
        billBtn.addActionListener(e -> calculateBill());

        setVisible(true);
    }

    // ===================== ADD ITEM =====================
    private void addItem() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter item name!");
                return;
            }

            int qty = Integer.parseInt(qtyField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            // Use the existing Item constructor in your Item.java
            Item item = new Item(name, qty, price);
            itemList.add(item);

            tableModel.addRow(new Object[]{
                    item.name,
                    item.quantity,
                    item.price,
                    item.getTotalPrice()
            });

            clearInputs();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric values for quantity and price!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding item: " + ex.getMessage());
        }
    }

    // ===================== RETURN ITEM =====================
    private void returnItem() {
        String name = JOptionPane.showInputDialog(this, "Enter item name to return:");
        if (name == null || name.trim().isEmpty()) return;

        boolean found = false;

        for (int i = 0; i < itemList.size(); i++) {
            Item item = itemList.get(i);

            if (item.name.equalsIgnoreCase(name.trim())) {
                found = true;

                String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity to return:");
                if (qtyStr == null) return;

                int qtyToReturn;
                try {
                    qtyToReturn = Integer.parseInt(qtyStr.trim());
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(this, "Enter a valid integer quantity!");
                    return;
                }

                if (qtyToReturn > item.quantity) {
                    JOptionPane.showMessageDialog(this, "Cannot return more than purchased!");
                    return;
                } else if (qtyToReturn == item.quantity) {
                    itemList.remove(i);
                    tableModel.removeRow(i);
                } else {
                    item.quantity -= qtyToReturn;
                    tableModel.setValueAt(item.quantity, i, 1);
                    tableModel.setValueAt(item.getTotalPrice(), i, 3);
                }
                break;
            }
        }

        if (!found)
            JOptionPane.showMessageDialog(this, "Item not found!");
    }

    // ===================== CALCULATE BILL =====================
    private void calculateBill() {
        double subtotal = 0;

        for (Item item : itemList) {
            subtotal += item.getTotalPrice();
        }

        double carry = carryBagCheck.isSelected() ? CARRY_BAG_COST : 0.0;
        double beforeDiscount = subtotal + carry;
        double discount = beforeDiscount * DISCOUNT_PERCENT;
        double finalAmount = beforeDiscount - discount;

        totalLabel.setText(String.format("Total: ₹%.2f", finalAmount));

        JOptionPane.showMessageDialog(this,
                "----- BILL DETAILS -----\n" +
                        String.format("Subtotal: ₹%.2f\n", subtotal) +
                        String.format("Carry Bag: %s\n", carry > 0 ? "₹2.00" : "No") +
                        String.format("Before Discount: ₹%.2f\n", beforeDiscount) +
                        String.format("Discount (15%%): -₹%.2f\n", discount) +
                        "------------------------------\n" +
                        String.format("Final Amount: ₹%.2f", finalAmount),
                "Final Bill",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void clearInputs() {
        nameField.setText("");
        qtyField.setText("");
        priceField.setText("");
    }

    // ===================== MAIN =====================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(SupermarketBillingGUI::new);
    }
}
