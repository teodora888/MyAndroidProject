package com.example.zadatak2.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.zadatak2.models.Product;

import java.util.List;

public class ProductAdapter extends ArrayAdapter<Product> {
    public ProductAdapter(Context context, List<Product> products) {
        super(context, 0, products);
    }


    @Override
    public View getView(int position, View convertView,ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(android.R.layout.simple_list_item_2, parent, false);

        }

        Product product = getItem(position);

//        android.R.layout.simple_list_item_1 → koristi jedan TextView (sa ID-jem @android:id/text1).
//        android.R.layout.simple_list_item_2 → koristi dva TextView-a (sa ID-jevima @android:id/text1 i @android:id/text2).
        TextView text1 = convertView.findViewById(android.R.id.text1);
        TextView text2 = convertView.findViewById(android.R.id.text2);

        assert product != null;
        text1.setText(product.getName() + " - $" + product.getPrice());
        text2.setText(product.getDescription());

        return convertView;

    }
}
