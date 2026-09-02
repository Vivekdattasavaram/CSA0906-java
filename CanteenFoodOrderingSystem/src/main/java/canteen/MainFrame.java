package canteen;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.sql.SQLException;

public class MainFrame extends JFrame {
    private final FoodDAO foodDAO = new FoodDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final OrderService orderService = new OrderService();

    private final DefaultTableModel menuModel = new DefaultTableModel(
            new Object[]{"ID","Food","Category","Price","Stock","Available"},0) {
        @Override public boolean isCellEditable(int r,int c){ return false; }
    };
    private final JTable menuTable = new JTable(menuModel);

    private final JTextField nameField = new JTextField();
    private final JTextField categoryField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField stockField = new JTextField();
    private final JCheckBox availableBox = new JCheckBox("Available", true);
    private final JTextField customerNameField = new JTextField();
    private final JTextField contactField = new JTextField();
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"Student","Faculty","Staff"});
    private final JTextField customerIdField = new JTextField();
    private final JTextArea billArea = new JTextArea();

    public MainFrame() {
        setTitle("Canteen Food Ordering and Billing System");
        setSize(1050,700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("CANTEEN FOOD ORDERING AND BILLING SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Register Customer", registrationPanel());
        tabs.addTab("Food Menu / Admin", adminPanel());
        tabs.addTab("Place Order", orderPanel());
        tabs.addTab("Orders", ordersPanel());
        add(tabs, BorderLayout.CENTER);

        loadMenu();
    }

    private JPanel registrationPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = gbc();
        addRow(p,g,0,"Name:",customerNameField);
        addRow(p,g,1,"Contact:",contactField);
        addRow(p,g,2,"Role:",roleBox);
        JButton register = new JButton("Register");
        g.gridx=1; g.gridy=3; p.add(register,g);

        register.addActionListener(e -> {
            try {
                String n = customerNameField.getText().trim();
                String c = contactField.getText().trim();
                if(n.isEmpty() || c.isEmpty()) throw new AppException("Name and contact are required.");
                int id = customerDAO.insert(new Customer(0,n,c,(String)roleBox.getSelectedItem()));
                customerIdField.setText(String.valueOf(id));
                JOptionPane.showMessageDialog(this,"Registered successfully. Customer ID: "+id);
            } catch(Exception ex) { showError(ex); }
        });
        return p;
    }

    private JPanel adminPanel() {
        JPanel outer = new JPanel(new BorderLayout(8,8));
        outer.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(6,2,5,5));
        form.add(new JLabel("Food Name")); form.add(nameField);
        form.add(new JLabel("Category")); form.add(categoryField);
        form.add(new JLabel("Price")); form.add(priceField);
        form.add(new JLabel("Stock")); form.add(stockField);
        form.add(new JLabel("")); form.add(availableBox);

        JPanel buttons = new JPanel();
        JButton add = new JButton("INSERT");
        JButton update = new JButton("UPDATE");
        JButton delete = new JButton("DELETE");
        JButton refresh = new JButton("SELECT / Refresh");
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(refresh);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        outer.add(south, BorderLayout.SOUTH);

        menuTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && menuTable.getSelectedRow() >= 0) {
                int r=menuTable.getSelectedRow();
                nameField.setText(String.valueOf(menuModel.getValueAt(r,1)));
                categoryField.setText(String.valueOf(menuModel.getValueAt(r,2)));
                priceField.setText(String.valueOf(menuModel.getValueAt(r,3)));
                stockField.setText(String.valueOf(menuModel.getValueAt(r,4)));
                availableBox.setSelected(Boolean.parseBoolean(String.valueOf(menuModel.getValueAt(r,5))));
            }
        });

        add.addActionListener(e -> {
            try {
                FoodItem f = formFood(0);
                foodDAO.insert(f); loadMenu(); clearFood();
                JOptionPane.showMessageDialog(this,"Food item inserted.");
            } catch(Exception ex){showError(ex);}
        });
        update.addActionListener(e -> {
            try {
                int r=menuTable.getSelectedRow();
                if(r<0) throw new AppException("Select a food item first.");
                int id=(int)menuModel.getValueAt(r,0);
                foodDAO.update(formFood(id)); loadMenu(); clearFood();
                JOptionPane.showMessageDialog(this,"Food item updated.");
            } catch(Exception ex){showError(ex);}
        });
        delete.addActionListener(e -> {
            try {
                int r=menuTable.getSelectedRow();
                if(r<0) throw new AppException("Select a food item first.");
                int id=(int)menuModel.getValueAt(r,0);
                foodDAO.delete(id); loadMenu(); clearFood();
                JOptionPane.showMessageDialog(this,"Food item deleted.");
            } catch(Exception ex){showError(ex);}
        });
        refresh.addActionListener(e -> loadMenu());
        return outer;
    }

    private JPanel orderPanel() {
        JPanel p = new JPanel(new BorderLayout(8,8));
        JPanel top = new JPanel(new GridLayout(1,4,5,5));
        top.add(new JLabel("Customer ID:"));
        top.add(customerIdField);
        JButton load = new JButton("Load Customer");
        top.add(load);
        JLabel status = new JLabel("Enter customer ID and add items.");
        top.add(status);
        p.add(top,BorderLayout.NORTH);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> selectedList = new JList<>(listModel);
        p.add(new JScrollPane(selectedList),BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout());
        JComboBox<FoodItem> itemBox = new JComboBox<>();
        JTextField qtyField = new JTextField("1",5);
        JButton add = new JButton("Add Item");
        JButton remove = new JButton("Remove");
        JButton place = new JButton("PLACE ORDER");
        controls.add(itemBox); controls.add(new JLabel("Qty:")); controls.add(qtyField);
        controls.add(add); controls.add(remove); controls.add(place);
        p.add(controls,BorderLayout.SOUTH);

        load.addActionListener(e -> {
            try {
                int id=Integer.parseInt(customerIdField.getText().trim());
                Customer c=customerDAO.findById(id);
                if(c==null) throw new AppException("Customer not found.");
                status.setText("Customer: "+c.getName()+" ("+c.getRole()+")");
            } catch(Exception ex){showError(ex);}
        });

        add.addActionListener(e -> {
            try {
                FoodItem f=(FoodItem)itemBox.getSelectedItem();
                int q=Integer.parseInt(qtyField.getText().trim());
                if(f==null || q<=0) throw new AppException("Select an item and enter a positive quantity.");
                listModel.addElement(f.getId()+"|"+f.getName()+"|"+q+"|₹"+f.getPrice()*q);
            } catch(Exception ex){showError(ex);}
        });
        remove.addActionListener(e -> {
            int i=selectedList.getSelectedIndex();
            if(i>=0) listModel.remove(i);
        });

        Runnable refill = () -> {
            itemBox.removeAllItems();
            try { for(FoodItem f:foodDAO.getAll()) if(f.isAvailable()) itemBox.addItem(f); }
            catch(SQLException ex){ SwingUtilities.invokeLater(() -> showError(ex)); }
        };
        load.addActionListener(e -> refill.run());

        place.addActionListener(e -> {
            try {
                int cid=Integer.parseInt(customerIdField.getText().trim());
                Customer c=customerDAO.findById(cid);
                if(c==null) throw new AppException("Customer not found.");
                List<OrderLine> lines=new ArrayList<>();
                for(int i=0;i<listModel.size();i++){
                    String[] parts=listModel.get(i).split("\\|");
                    int fid=Integer.parseInt(parts[0]);
                    int q=Integer.parseInt(parts[2]);
                    FoodItem chosen=null;
                    for(FoodItem f:foodDAO.getAll()) if(f.getId()==fid) {chosen=f;break;}
                    if(chosen!=null) lines.add(new OrderLine(chosen,q));
                }
                int orderId=orderService.placeOrder(c,lines);
                Order o=new Order(orderId,c);
                for(OrderLine l:lines) o.addLine(l);
                o.setStatus("PLACED");
                billArea.setText(new Bill(o).printBill());
                listModel.clear();
                loadMenu();
                JOptionPane.showMessageDialog(this,"Order placed successfully. Order ID: "+orderId);
            } catch(Exception ex){showError(ex);}
        });

        refill.run();
        return p;
    }

    private JPanel ordersPanel() {
        JPanel p=new JPanel(new BorderLayout());
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced",Font.PLAIN,13));
        p.add(new JScrollPane(billArea),BorderLayout.CENTER);
        JLabel note=new JLabel("The latest generated bill is shown here.");
        p.add(note,BorderLayout.SOUTH);
        return p;
    }

    private FoodItem formFood(int id) throws AppException {
        try {
            String n=nameField.getText().trim(), cat=categoryField.getText().trim();
            double price=Double.parseDouble(priceField.getText().trim());
            int stock=Integer.parseInt(stockField.getText().trim());
            if(n.isEmpty()||cat.isEmpty()||price<0||stock<0) throw new AppException("Enter valid food details.");
            return new FoodItem(id,n,cat,price,stock,availableBox.isSelected());
        } catch(NumberFormatException ex){throw new AppException("Price and stock must be numeric.");}
    }

    private void loadMenu() {
        try {
            menuModel.setRowCount(0);
            List<FoodItem> items=foodDAO.getAll();
            for(FoodItem f:items)
                menuModel.addRow(new Object[]{f.getId(),f.getName(),f.getCategory(),f.getPrice(),f.getStock(),f.isAvailable()});
            orderService.refreshFoodCache();
        } catch(Exception ex){ showError(ex); }
    }

    private void clearFood() {
        nameField.setText(""); categoryField.setText(""); priceField.setText(""); stockField.setText("");
        availableBox.setSelected(true);
    }

    private static GridBagConstraints gbc() {
        GridBagConstraints g=new GridBagConstraints();
        g.insets=new Insets(8,8,8,8); g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1;
        return g;
    }
    private static void addRow(JPanel p,GridBagConstraints g,int y,String label,Component comp) {
        g.gridx=0; g.gridy=y; g.weightx=0; p.add(new JLabel(label),g);
        g.gridx=1; g.weightx=1; p.add(comp,g);
    }
    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
    }
}
