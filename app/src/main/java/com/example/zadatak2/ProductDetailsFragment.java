package com.example.zadatak2;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.zadatak2.models.Product;
import com.example.zadatak2.repositories.ProductRepository;

public class ProductDetailsFragment extends Fragment {
    private static final String ARG_PRODUCT_ID = "product_id";
    private static final String ARG_NAME = "name";
    private static final String ARG_DESCRIPTION = "description";
    private static final String ARG_PRICE = "price";

    private ProductRepository productRepository;
    private int productId;
    private String name;
    private String description;
    private double price;

    private TextView nameText;
    private TextView descriptionText;
    private TextView priceText;

    public ProductDetailsFragment() { }

    public static ProductDetailsFragment newInstance(Product product) {
        ProductDetailsFragment fragment = new ProductDetailsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PRODUCT_ID, product.getId());
        args.putString(ARG_NAME, product.getName());
        args.putString(ARG_DESCRIPTION, product.getDescription());
        args.putDouble(ARG_PRICE, product.getPrice());
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_product_details, container, false);

        productRepository = new ProductRepository(getContext());

        // Views
        nameText = view.findViewById(R.id.productName);
        descriptionText = view.findViewById(R.id.productDescription);
        priceText = view.findViewById(R.id.productPrice);
        Button updateButton = view.findViewById(R.id.updateButton);
        Button deleteButton = view.findViewById(R.id.deleteButton);

        // Get arguments
        if (getArguments() != null) {
            productId = getArguments().getInt(ARG_PRODUCT_ID);
            name = getArguments().getString(ARG_NAME);
            description = getArguments().getString(ARG_DESCRIPTION);
            price = getArguments().getDouble(ARG_PRICE);
        }

        // Set initial UI
        updateUI();

        // Button listeners
        updateButton.setOnClickListener(v -> showEditDialog());
        deleteButton.setOnClickListener(v -> deleteProduct());

        return view;
    }

    private void updateUI() {
        nameText.setText(name);
        descriptionText.setText(description);
        priceText.setText(String.valueOf(price));
    }

    private void showEditDialog() {
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.dialog_product);

        EditText nameEdit = dialog.findViewById(R.id.productNameEditText);
        EditText descEdit = dialog.findViewById(R.id.productDescriptionEditText);
        EditText priceEdit = dialog.findViewById(R.id.productPriceEditText);
        Button saveButton = dialog.findViewById(R.id.saveButton);
        Button cancelButton = dialog.findViewById(R.id.cancelButton);

        // Pre-fill current values
        nameEdit.setText(name);
        descEdit.setText(description);
        priceEdit.setText(String.valueOf(price));

        saveButton.setOnClickListener(v -> {
            name = nameEdit.getText().toString().trim();
            description = descEdit.getText().toString().trim();
            price = Double.parseDouble(priceEdit.getText().toString().trim());

            Product updatedProduct = new Product(productId, name, description, price);
            updatedProduct.setId(productId);
            productRepository.updateProduct(productId, updatedProduct);

            updateUI();
            dialog.dismiss();
            Toast.makeText(getContext(), "Product updated", Toast.LENGTH_SHORT).show();
        });

        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void deleteProduct() {
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Delete the product
                    productRepository.deleteProduct(productId);
                    Toast.makeText(getContext(), "Product deleted", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().popBackStack();
                })
                .setNegativeButton("No", (dialog, which) -> {
                    // Just dismiss the dialog
                    dialog.dismiss();
                })
                .show();
    }
}
