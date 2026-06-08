package com.example.bantuyaallah.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.util.SessionManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {
    private SessionManager sessionManager;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ★★★ TAMBAHIN INI ★★★
        setSupportActionBar(findViewById(R.id.toolbar));

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);

        // Request notification permission for Android 13+
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) 
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this, 
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        setupViewPager();
    }
    private void setupViewPager() {
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText(getString(R.string.tugas_belum_kelar));
                            break;
                        case 1:
                            tab.setText(getString(R.string.tugas_dah_kelar));
                            break;
                        case 2:
                            tab.setText(getString(R.string.catatan_guru));
                            break;
                    }
                }
        ).attach();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        // Setup search functionality - PERBAIKAN: Gunakan androidx.appcompat.widget.SearchView
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Search functionality will be handled in fragments
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Search as you type
                performSearch(newText);
                return true;
            }
        });

        return true;
    }

    public void refreshAllTabs() {
        if (viewPager != null && viewPager.getAdapter() instanceof ViewPagerAdapter) {
            ViewPagerAdapter adapter = (ViewPagerAdapter) viewPager.getAdapter();
            
            androidx.fragment.app.Fragment fragment0 = adapter.getRegisteredFragment(0);
            if (fragment0 instanceof com.example.bantuyaallah.fragment.MateriFragment) {
                ((com.example.bantuyaallah.fragment.MateriFragment) fragment0).refreshData();
            }
            
            androidx.fragment.app.Fragment fragment1 = adapter.getRegisteredFragment(1);
            if (fragment1 instanceof com.example.bantuyaallah.fragment.TugasDahKelarFragment) {
                ((com.example.bantuyaallah.fragment.TugasDahKelarFragment) fragment1).refreshData();
            }
            
            androidx.fragment.app.Fragment fragment2 = adapter.getRegisteredFragment(2);
            if (fragment2 instanceof com.example.bantuyaallah.fragment.CatatanGuruFragment) {
                ((com.example.bantuyaallah.fragment.CatatanGuruFragment) fragment2).refreshData();
            }
        }
    }

    private void performSearch(String query) {
        if (viewPager != null && viewPager.getAdapter() instanceof ViewPagerAdapter) {
            ViewPagerAdapter adapter = (ViewPagerAdapter) viewPager.getAdapter();
            int currentItem = viewPager.getCurrentItem();
            if (currentItem == 0) {
                androidx.fragment.app.Fragment fragment = adapter.getRegisteredFragment(0);
                if (fragment instanceof com.example.bantuyaallah.fragment.MateriFragment) {
                    ((com.example.bantuyaallah.fragment.MateriFragment) fragment).performSearch(query);
                }
            } else if (currentItem == 1) {
                androidx.fragment.app.Fragment fragment = adapter.getRegisteredFragment(1);
                if (fragment instanceof com.example.bantuyaallah.fragment.TugasDahKelarFragment) {
                    ((com.example.bantuyaallah.fragment.TugasDahKelarFragment) fragment).performSearch(query);
                }
            } else if (currentItem == 2) {
                androidx.fragment.app.Fragment fragment = adapter.getRegisteredFragment(2);
                if (fragment instanceof com.example.bantuyaallah.fragment.CatatanGuruFragment) {
                    ((com.example.bantuyaallah.fragment.CatatanGuruFragment) fragment).performSearch(query);
                }
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            sessionManager.logout();
            Toast.makeText(this, "Logout berhasil", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}