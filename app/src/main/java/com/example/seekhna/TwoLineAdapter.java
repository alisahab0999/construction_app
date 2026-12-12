package com.example.seekhna;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import java.util.ArrayList;

public class TwoLineAdapter extends ArrayAdapter<String[]> {

    public TwoLineAdapter(Context context, ArrayList<String[]> rows) {
        super(context, 0, rows);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.list_item_two_line, parent, false);
        }
        String[] row = getItem(position);
        ((TextView) convertView.findViewById(R.id.tvTitle)).setText(row[0]);
        ((TextView) convertView.findViewById(R.id.tvSub)).setText(row[1]);
        ((TextView) convertView.findViewById(R.id.tvRight)).setText(row[2]);
        return convertView;
    }
}