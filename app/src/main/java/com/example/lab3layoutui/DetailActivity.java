package com.example.lab3layoutui;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {
    public static final String EXTRA_ACTION = "action";
    public static final String ACTION_DELETE = "delete";
    public static final String ACTION_REUSE = "reuse";

    public static Intent newIntent(Context context, Calculation c) {
        return new Intent(context, DetailActivity.class)
                .putExtra("id", c.id)
                .putExtra("numberA", c.numberA)
                .putExtra("numberB", c.numberB)
                .putExtra("operation", c.operation)
                .putExtra("result", c.result)
                .putExtra("time", c.time);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        Intent in = getIntent();
        long id = in.getLongExtra("id", -1);
        double a = in.getDoubleExtra("numberA", 0);
        double b = in.getDoubleExtra("numberB", 0);
        String op = in.getStringExtra("operation");
        Calculation c = new Calculation(id, a, b, op,
                in.getDoubleExtra("result", 0), in.getLongExtra("time", 0));

        setText(R.id.tvExpression, c.getExpression());
        setText(R.id.tvResult, Calculation.format(c.result));
        setText(R.id.tvNumberA, Calculation.format(a));
        setText(R.id.tvNumberB, Calculation.format(b));
        setText(R.id.tvOperation, getString(Operation.fromSymbol(op).nameRes));
        setText(R.id.tvTime, c.getTimeText());

        findViewById(R.id.btnReuse).setOnClickListener(v -> {
            setResult(RESULT_OK, new Intent().putExtra(EXTRA_ACTION, ACTION_REUSE)
                    .putExtra("numberA", a).putExtra("numberB", b).putExtra("operation", op));
            finish();
        });
        findViewById(R.id.btnDelete).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage(R.string.confirm_delete)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    setResult(RESULT_OK, new Intent().putExtra(EXTRA_ACTION, ACTION_DELETE)
                            .putExtra("id", id));
                    finish();
                }).show());
        findViewById(R.id.btnShare).setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, c.toString());
            open(Intent.createChooser(send, getString(R.string.share)));
        });
    }

    private void setText(int viewId, String text) {
        ((TextView) findViewById(viewId)).setText(text);
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
