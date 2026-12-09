package com.example.seekhna;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;

public class MaterialAdapter extends ArrayAdapter<Material> {

    public MaterialAdapter(Context context, ArrayList<Material> items) {
        super(context, 0, items);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.list_item_material, parent, false);
        }
        Material m = getItem(position);
        String info = String.format("%s: Rs %.0f per %s", m.name, m.price, m.unit);

        ((TextView) convertView.findViewById(R.id.tvMaterialName)).setText(m.name);
        ((TextView) convertView.findViewById(R.id.tvMaterialPrice))
                .setText(String.format("Rs %.0f per %s", m.price, m.unit));

        // Popup menu on the three dots of this row
        TextView btnMore = convertView.findViewById(R.id.btnMore);
        btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(getContext(), v);
            popup.getMenuInflater().inflate(R.menu.menu_popup, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.pop_details) {
                    new AlertDialog.Builder(getContext())
                            .setTitle(m.name)
                            .setMessage(info)
                            .setPositiveButton("OK", null)
                            .show();
                } else if (item.getItemId() == R.id.pop_share) {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, info);
                    getContext().startActivity(Intent.createChooser(send, "Share price"));
                }
                return true;
            });
            popup.show();
        });
        return convertView;
    }
}