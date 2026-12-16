package com.example.lab3layoutui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class CalculationAdapter extends ArrayAdapter<Calculation> {
    public CalculationAdapter(Context context, List<Calculation> data) {
        super(context, 0, data);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_calculation, parent, false);
            h = new ViewHolder(convertView);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Calculation c = getItem(position);
        Operation op = Operation.fromSymbol(c.operation);
        int color = getContext().getColor(op.colorRes);
        h.icon.setImageResource(op.iconRes);
        h.icon.setImageTintList(ColorStateList.valueOf(color));
        h.icon.setBackgroundTintList(ColorStateList.valueOf(getContext().getColor(op.lightColorRes)));
        h.expression.setText(c.getExpression());
        h.result.setText(Calculation.format(c.result));
        h.result.setTextColor(color);
        h.time.setText(c.getTimeText());
        return convertView;
    }

    // Giữ sẵn các View con để không phải findViewById lại khi cuộn.
    private static class ViewHolder {
        final ImageView icon;
        final TextView expression, result, time;

        ViewHolder(View row) {
            icon = row.findViewById(R.id.ivIcon);
            expression = row.findViewById(R.id.tvExpression);
            result = row.findViewById(R.id.tvResult);
            time = row.findViewById(R.id.tvTime);
        }
    }
}
