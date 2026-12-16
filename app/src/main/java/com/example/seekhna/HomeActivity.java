package com.example.seekhna;

import android.os.Bundle;
import android.view.Menu;
import android.content.Intent;
import android.view.MenuItem;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import android.widget.Toast;
public class HomeActivity extends AppCompatActivity {
    DrawerLayout drawer;
    ViewPager2 viewPager;
    Fragment[] fragments = new Fragment[4];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        String[] titles = {getString(R.string.tab_materials), getString(R.string.tab_projects),
                getString(R.string.tab_tasks), getString(R.string.tab_expenses)};

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawer = findViewById(R.id.drawerLayout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        viewPager = findViewById(R.id.viewPager);
        viewPager.setOffscreenPageLimit(3);
        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                Fragment f;
                switch (position) {
                    case 1:
                        f = new ProjectsFragment();
                        break;
                    case 2:
                        f = new TasksFragment();
                        break;
                    case 3:
                        f = new ExpensesFragment();
                        break;
                    default:
                        f = new MaterialsFragment();
                }
                fragments[position] = f;
                return f;
            }

            @Override
            public int getItemCount() {
                return 4;
            }
        });

        TabLayout tabs = findViewById(R.id.tabLayout);
        new TabLayoutMediator(tabs, viewPager,
                (tab, position) -> tab.setText(titles[position])).attach();

        int startTab = getIntent().getIntExtra("tab", 0);
        viewPager.setCurrentItem(startTab, false);
        getSupportActionBar().setTitle(titles[startTab]);
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                getSupportActionBar().setTitle(titles[position]);
            }
        });

        NavigationView nav = findViewById(R.id.navView);
        nav.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            drawer.closeDrawer(GravityCompat.START);
            if (id == R.id.nav_dashboard) {
                finish();
            } else if (id == R.id.nav_materials) {
                viewPager.setCurrentItem(0);
            } else if (id == R.id.nav_projects) {
                viewPager.setCurrentItem(1);
            } else if (id == R.id.nav_tasks) {
                viewPager.setCurrentItem(2);
            } else if (id == R.id.nav_expenses) {
                viewPager.setCurrentItem(3);
            } else if (id == R.id.nav_mixes) {
                openMixes();
            } else if (id == R.id.nav_about) {
                showAbout();
            }
            return true;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    void showAbout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_text)
                .setPositiveButton("OK", null)
                .show();
    }

    void openMixes() {
        Intent i = new Intent(this, HostActivity.class);
        i.putExtra("screen", "mixes");
        startActivity(i);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }
    void uploadPrices() {
        DbHelper db = new DbHelper(this);
        SupabaseSync.upload(this, db, (ok, msg) -> {
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            if (ok) NotificationHelper.show(this, "Cloud sync", msg);
        });
    }

    void downloadPrices() {
        DbHelper db = new DbHelper(this);
        SupabaseSync.download(this, db, (ok, msg) -> {
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            if (ok) {
                NotificationHelper.show(this, "Cloud sync", msg);
                if (fragments[0] instanceof MaterialsFragment) {
                    ((MaterialsFragment) fragments[0]).loadData();
                }
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add) {
            Fragment f = fragments[viewPager.getCurrentItem()];
            if (f instanceof Addable) ((Addable) f).onAddClicked();
            return true;
        } else if (id == R.id.action_upload) {
            uploadPrices();
            return true;
        } else if (id == R.id.action_download) {
            downloadPrices();
            return true;
        } else if (id == R.id.action_mixes) {
            openMixes();
            return true;
        } else if (id == R.id.action_about) {
            showAbout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}