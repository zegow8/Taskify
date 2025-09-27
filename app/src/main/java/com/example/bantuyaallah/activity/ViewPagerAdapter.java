package com.example.bantuyaallah.activity;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.example.bantuyaallah.fragment.MateriFragment;
import com.example.bantuyaallah.fragment.CatatanGuruFragment;

public class ViewPagerAdapter extends FragmentStateAdapter {
    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 1) {
            return new CatatanGuruFragment();
        }
        return new MateriFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}