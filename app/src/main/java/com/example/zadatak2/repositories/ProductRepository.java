package com.example.zadatak2.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.zadatak2.databases.DatabaseHelper;
import com.example.zadatak2.models.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductRepository {
    private DatabaseHelper dbHelper;

    public ProductRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // CREATE
    public Product addProduct(Product product) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // dbHelper.onUpgrade(db, 4, 5);
        // db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", product.getName());
        values.put("description", product.getDescription());
        values.put("price", product.getPrice());

        long id = db.insert(DatabaseHelper.TABLE_PRODUCTS, null, values);
        db.close();

        // Set the generated ID into the product object
        product.setId((int) id);
        return product;
    }

    // READ
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                products.add(new Product(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("price"))
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return products;
    }

    // UPDATE
    public int updateProduct(int id, Product product) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", product.getName());
        values.put("description", product.getDescription());
        values.put("price", product.getPrice());

        int rows = db.update(DatabaseHelper.TABLE_PRODUCTS, values, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // DELETE
    public int deleteProduct(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_PRODUCTS, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}
