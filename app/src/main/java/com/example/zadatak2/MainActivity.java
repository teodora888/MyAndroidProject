package com.example.zadatak2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);



        initToolbar();
        initNavigationDrawer();
        initButtons();

        // Prikazuj MainScreen po default-u
        openFragment(new ProductsScreenFragment());
    }

    /** Inicijalizuje Toolbar */
    private void initToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    /** Inicijalizuje NavigationDrawer i postavlja listener */
    private void initNavigationDrawer() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        Toolbar toolbar = findViewById(R.id.toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_main) {
                openFragment(new ProductsScreenFragment());
            } else if (id == R.id.nav_account) {
                openFragment(new AccountScreenFragment());
            } else if (id == R.id.nav_notifications) {
                openFragment(new NotificationsScreenFragment());
            } else if (id == R.id.nav_logout) {
                logout();
            }   else if (id == R.id.nav_notes) {
                openFragment(new NotesScreenFragment());
        }
            drawerLayout.closeDrawers();
            return true;
        });
    }

    private void logout() {
        // Ukloni sve podatke iz SharedPreferences
        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear(); // briše sve podatke
        editor.apply();

        // Vrati korisnika na LoginActivity
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /** Inicijalizuje dugmad koja su u layout-u (ako ih ima) */
    private void initButtons() {
        Button btnMain = findViewById(R.id.btn_main);
        Button btnAccount = findViewById(R.id.btn_account);
        Button btnNotifications = findViewById(R.id.btn_notifications);

        // Učitaj ulogovanog korisnika iz SharedPreferences
        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        String role = prefs.getString("logged_in_role", "guest"); // default je guest

        // Prikazi dugme samo ako je admin
        if ("admin".equalsIgnoreCase(role)) {
            btnNotifications.setVisibility(View.VISIBLE);
        } else {
            btnNotifications.setVisibility(View.GONE);
        }

        btnMain.setOnClickListener(v -> openFragment(new ProductsScreenFragment()));
        btnAccount.setOnClickListener(v -> openFragment(new AccountScreenFragment()));
        btnNotifications.setOnClickListener(v -> openFragment(new NotificationsScreenFragment()));
    }

    /** Metoda za otvaranje fragmenta u container-u */
    private void openFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }
}
