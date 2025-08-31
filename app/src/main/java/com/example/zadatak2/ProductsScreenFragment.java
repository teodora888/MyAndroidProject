package com.example.zadatak2;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.zadatak2.adapters.ProductAdapter;
import com.example.zadatak2.models.Product;
import com.example.zadatak2.repositories.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class ProductsScreenFragment extends Fragment {

    private List<Product> productList;
    private final List<Product> filteredList = new ArrayList<>();
    private ProductAdapter adapter;
    private ListView listView;
    private SearchView searchView;
    private Spinner spinner;
    private ProductRepository productRepository;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_products_screen, container, false);

        productRepository = new ProductRepository(getContext());
        initViews(view);
        loadProducts();
        initListeners();

        return view;
    }

    // --- Initialization ---
    private void initViews(View view) {
        listView = view.findViewById(R.id.productsListView);
        searchView = view.findViewById(R.id.searchView);
        spinner = view.findViewById(R.id.filterSpinner);

        Button addProductButton = view.findViewById(R.id.addProductButton);
        addProductButton.setOnClickListener(v -> showAddProductDialog());
    }

    private void loadProducts() {
        productList = productRepository.getAllProducts();
        filteredList.clear();
        filteredList.addAll(productList);

        adapter = new ProductAdapter(getContext(), filteredList);
        listView.setAdapter(adapter);
    }

    private void initListeners() {
        listView.setOnItemClickListener((parent, view, position, id) -> openProductDetails(filteredList.get(position)));
        setupSearchView();
        setupSpinner();
    }

    // --- Filtering ---
    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                filterProducts(newText, getSelectedFilter());
                return false;
            }
            @Override public boolean onQueryTextSubmit(String query) { return false; }
        });
    }

    private void setupSpinner() {
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterProducts(searchView.getQuery().toString(), getSelectedFilter());
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private String getSelectedFilter() {
        return spinner.getSelectedItem() != null ? spinner.getSelectedItem().toString() : "All";
    }

    private void filterProducts(String search, String filter) {
        filteredList.clear();

        for (Product p : productList) {
            boolean matchesSearch = p.getName().toLowerCase().contains(search.toLowerCase());
            boolean matchesFilter = matchesFilter(p, filter);

            if (matchesSearch && matchesFilter) {
                filteredList.add(p);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private boolean matchesFilter(Product p, String filter) {
        switch (filter) {
            case "Price < 1000": return p.getPrice() < 1000;
            case "Price >= 1000": return p.getPrice() >= 1000;
            case "All": default: return true;
        }
    }

    // --- Product Dialog ---
    private void showAddProductDialog() {
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.dialog_product);

        EditText nameEdit = dialog.findViewById(R.id.productNameEditText);
        EditText descEdit = dialog.findViewById(R.id.productDescriptionEditText);
        EditText priceEdit = dialog.findViewById(R.id.productPriceEditText);
        Button saveButton = dialog.findViewById(R.id.saveButton);
        Button cancelButton = dialog.findViewById(R.id.cancelButton);

        saveButton.setOnClickListener(v -> {
            addProduct(nameEdit, descEdit, priceEdit, dialog);
        });

        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void addProduct(EditText nameEdit, EditText descEdit, EditText priceEdit, Dialog dialog) {
        String name = nameEdit.getText().toString().trim();
        String desc = descEdit.getText().toString().trim();
        double price = Double.parseDouble(priceEdit.getText().toString().trim());

        Product product = productRepository.addProduct(new Product(name, desc, price));
        productList.add(product);
        filteredList.add(product);

        adapter.notifyDataSetChanged();
        dialog.dismiss();

        Toast.makeText(getContext(), "Product added!", Toast.LENGTH_SHORT).show();
    }

    // --- Navigation ---
    private void openProductDetails(Product product) {
        Fragment fragment = ProductDetailsFragment.newInstance(product);

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
