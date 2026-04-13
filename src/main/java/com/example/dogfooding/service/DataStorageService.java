package com.example.dogfooding.service;

import com.example.dogfooding.model.User;
import com.example.dogfooding.model.Product;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataStorageService {
    private static final String DATA_DIR = "src\\data";
    private static final String USERS_FILE = DATA_DIR + "\\users.txt";
    private static final String PRODUCTS_FILE = DATA_DIR + "\\products.txt";
    
    public DataStorageService() {
        ensureDataDirectoryExists();
    }
    
    private void ensureDataDirectoryExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    public void saveUser(User user) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            writer.write(user.getId() + "," + user.getName() + "," + user.getEmail());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error saving user: " + e.getMessage());
        }
    }
    
    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);
        
        if (!file.exists()) {
            return users;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    User user = new User(
                        Integer.parseInt(parts[0]),
                        parts[1],
                        parts[2]
                    );
                    users.add(user);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        
        return users;
    }
    
    public void saveProduct(Product product) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PRODUCTS_FILE, true))) {
            writer.write(product.getId() + "," + product.getName() + "," + 
                        product.getPrice() + "," + product.getQuantity());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error saving product: " + e.getMessage());
        }
    }
    
    public List<Product> loadProducts() {
        List<Product> products = new ArrayList<>();
        File file = new File(PRODUCTS_FILE);
        
        if (!file.exists()) {
            return products;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    Product product = new Product(
                        Integer.parseInt(parts[0]),
                        parts[1],
                        Double.parseDouble(parts[2]),
                        Integer.parseInt(parts[3])
                    );
                    products.add(product);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
        
        return products;
    }
    
    public void clearAllData() {
        File usersFile = new File(USERS_FILE);
        File productsFile = new File(PRODUCTS_FILE);
        
        if (usersFile.exists()) {
            usersFile.delete();
        }
        if (productsFile.exists()) {
            productsFile.delete();
        }
    }
}
