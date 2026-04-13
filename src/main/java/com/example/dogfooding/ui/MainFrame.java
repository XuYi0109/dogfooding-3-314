package com.example.dogfooding.ui;

import com.example.dogfooding.model.User;
import com.example.dogfooding.model.Product;
import com.example.dogfooding.service.DataStorageService;
import com.example.dogfooding.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private DataStorageService storageService;
    private JTabbedPane tabbedPane;
    
    private JTextField userIdField;
    private JTextField userNameField;
    private JTextField userEmailField;
    
    private JTextField productIdField;
    private JTextField productNameField;
    private JTextField productPriceField;
    private JTextField productQuantityField;
    
    private JTable usersTable;
    private DefaultTableModel usersTableModel;
    private JTable productsTable;
    private DefaultTableModel productsTableModel;
    
    public MainFrame() {
        storageService = new DataStorageService();
        initializeUI();
        loadData();
    }
    
    private void initializeUI() {
        setTitle("数据管理系统");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        
        JPanel userPanel = createUserPanel();
        JPanel productPanel = createProductPanel();
        
        tabbedPane.addTab("用户管理", userPanel);
        tabbedPane.addTab("产品管理", productPanel);
        
        add(tabbedPane);
    }
    
    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("用户信息"));
        
        inputPanel.add(new JLabel("ID:"));
        userIdField = new JTextField();
        inputPanel.add(userIdField);
        
        inputPanel.add(new JLabel("姓名:"));
        userNameField = new JTextField();
        inputPanel.add(userNameField);
        
        inputPanel.add(new JLabel("邮箱:"));
        userEmailField = new JTextField();
        inputPanel.add(userEmailField);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addUserButton = new JButton("添加用户");
        JButton refreshUsersButton = new JButton("刷新列表");
        JButton clearUsersButton = new JButton("清除数据");
        
        buttonPanel.add(addUserButton);
        buttonPanel.add(refreshUsersButton);
        buttonPanel.add(clearUsersButton);
        
        addUserButton.addActionListener(e -> addUser());
        refreshUsersButton.addActionListener(e -> loadUsers());
        clearUsersButton.addActionListener(e -> clearAllData());
        
        String[] userColumns = {"ID", "姓名", "邮箱"};
        usersTableModel = new DefaultTableModel(userColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersTableModel);
        JScrollPane userScrollPane = new JScrollPane(usersTable);
        
        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(userScrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("产品信息"));
        
        inputPanel.add(new JLabel("ID:"));
        productIdField = new JTextField();
        inputPanel.add(productIdField);
        
        inputPanel.add(new JLabel("名称:"));
        productNameField = new JTextField();
        inputPanel.add(productNameField);
        
        inputPanel.add(new JLabel("价格:"));
        productPriceField = new JTextField();
        inputPanel.add(productPriceField);
        
        inputPanel.add(new JLabel("数量:"));
        productQuantityField = new JTextField();
        inputPanel.add(productQuantityField);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addProductButton = new JButton("添加产品");
        JButton refreshProductsButton = new JButton("刷新列表");
        
        buttonPanel.add(addProductButton);
        buttonPanel.add(refreshProductsButton);
        
        addProductButton.addActionListener(e -> addProduct());
        refreshProductsButton.addActionListener(e -> loadProducts());
        
        String[] productColumns = {"ID", "名称", "价格", "数量"};
        productsTableModel = new DefaultTableModel(productColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productsTable = new JTable(productsTableModel);
        JScrollPane productScrollPane = new JScrollPane(productsTable);
        
        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(productScrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void addUser() {
        try {
            int id = Integer.parseInt(userIdField.getText().trim());
            String name = userNameField.getText().trim();
            String email = userEmailField.getText().trim();
            
            if (!Validator.isValidName(name)) {
                JOptionPane.showMessageDialog(this, "姓名至少需要 2 个字符", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!Validator.isValidEmail(email)) {
                JOptionPane.showMessageDialog(this, "邮箱格式不正确", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            User user = new User(id, name, email);
            storageService.saveUser(user);
            
            JOptionPane.showMessageDialog(this, "用户添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            
            userIdField.setText("");
            userNameField.setText("");
            userEmailField.setText("");
            
            loadUsers();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID 必须是数字", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addProduct() {
        try {
            int id = Integer.parseInt(productIdField.getText().trim());
            String name = productNameField.getText().trim();
            double price = Double.parseDouble(productPriceField.getText().trim());
            int quantity = Integer.parseInt(productQuantityField.getText().trim());
            
            if (!Validator.isValidName(name)) {
                JOptionPane.showMessageDialog(this, "产品名称至少需要 2 个字符", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!Validator.isValidPrice(price)) {
                JOptionPane.showMessageDialog(this, "价格不能为负数", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!Validator.isValidQuantity(quantity)) {
                JOptionPane.showMessageDialog(this, "数量不能为负数", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Product product = new Product(id, name, price, quantity);
            storageService.saveProduct(product);
            
            JOptionPane.showMessageDialog(this, "产品添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            
            productIdField.setText("");
            productNameField.setText("");
            productPriceField.setText("");
            productQuantityField.setText("");
            
            loadProducts();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID、价格和数量必须是数字", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadUsers() {
        usersTableModel.setRowCount(0);
        List<User> users = storageService.loadUsers();
        
        for (User user : users) {
            usersTableModel.addRow(new Object[]{user.getId(), user.getName(), user.getEmail()});
        }
    }
    
    private void loadProducts() {
        productsTableModel.setRowCount(0);
        List<Product> products = storageService.loadProducts();
        
        for (Product product : products) {
            productsTableModel.addRow(new Object[]{product.getId(), product.getName(), 
                                                   product.getPrice(), product.getQuantity()});
        }
    }
    
    private void loadData() {
        loadUsers();
        loadProducts();
    }
    
    private void clearAllData() {
        int result = JOptionPane.showConfirmDialog(this, "确定要清除所有数据吗？", "确认", 
                                                    JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            storageService.clearAllData();
            loadData();
            JOptionPane.showMessageDialog(this, "数据已清除", "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
