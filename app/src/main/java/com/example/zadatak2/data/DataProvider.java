package com.example.zadatak2.data;

import com.example.zadatak2.models.Product;
import com.example.zadatak2.models.User;

import java.util.ArrayList;
import java.util.List;

public class DataProvider {

    public static List<User> getUsers() {
        List<User> users = new ArrayList<>();
        users.add(new User("Teodora", "Nedic", 1991, "teodora@gmail.com", "teodora123", "admin"));
        users.add(new User("Jane", "Doe", 1990, "jane@gmail.com", "jane123", "role"));
        return users;
    }

    public static List<Product> getProducts() {
        List<Product> products = new ArrayList<>();

        products.add(new Product("Laptop", "Gaming laptop", 1200));
        products.add(new Product("Phone", "Android phone", 800));
        products.add(new Product("Headphones", "Wireless", 90));
        products.add(new Product("Mouse", "Gaming mouse", 50));
        return products;
    }

    public static User getUser() {
        List<User> users = getUsers();
        if (!users.isEmpty()) {
            return users.get(0);

        }
        return null;
    }
}
