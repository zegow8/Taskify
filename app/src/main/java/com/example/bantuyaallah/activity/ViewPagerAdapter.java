package com.example.bantuyaallah.activity;

import android.util.SparseArray;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.example.bantuyaallah.fragment.MateriFragment;
import com.example.bantuyaallah.fragment.TugasDahKelarFragment;
import com.example.bantuyaallah.fragment.CatatanGuruFragment;

public class ViewPagerAdapter extends FragmentStateAdapter {
    private final SparseArray<Fragment> registeredFragments = new SparseArray<>();

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        Fragment fragment;
        switch (position) {
            case 0:
                fragment = new MateriFragment();
                break;
            case 1:
                fragment = new TugasDahKelarFragment();
                break;
            case 2:
                fragment = new CatatanGuruFragment();
                break;
            default:
                fragment = new MateriFragment();
                break;
        }
        registeredFragments.put(position, fragment);
        return fragment;
    }

    public Fragment getRegisteredFragment(int position) {
        return registeredFragments.get(position);
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}