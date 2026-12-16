package com.example.lab3layoutui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private static final int[] OPERATION_BUTTONS = {R.id.btnAdd, R.id.btnSubtract, R.id.btnMultiply,
            R.id.btnDivide};

    private EditText etA, etB;
    private TextView tvResult;
    private Operation operation = Operation.ADD;
    private HistoryStore store;
    private final ArrayList<String> results = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private ListView list;

    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::onChildResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        etA = findViewById(R.id.etA);
        etB = findViewById(R.id.etB);
        tvResult = findViewById(R.id.tvResult);
        store = HistoryStore.get(this);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, results);
        list = findViewById(R.id.lvResults);
        list.setAdapter(adapter);
        list.setOnItemClickListener((p, row, pos, id) ->
                launcher.launch(DetailActivity.newIntent(this, store.getAll().get(pos))));
        list.setOnItemLongClickListener((p, row, pos, rowId) -> {
            long id = store.getAll().get(pos).id;
            new AlertDialog.Builder(this).setMessage(R.string.confirm_delete)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.delete, (d, w) -> {
                        store.delete(id);
                        refresh();
                    }).show();
            return true;
        });

        String saved = savedInstanceState == null ? null : savedInstanceState.getString("operation");
        select(saved == null ? Operation.ADD : Operation.fromSymbol(saved));

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        findViewById(R.id.btnReset).setOnClickListener(v -> {
            etA.setText("");
            etB.setText("");
            tvResult.setText("");
            select(Operation.ADD);
            etA.requestFocus();
        });
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                launcher.launch(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.header).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    @Override
    protected void onResume() { super.onResume(); refresh(); }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("operation", operation.symbol);
    }

    // Cách 1: được gọi từ android:onClick trong XML.
    public void onOperationClick(View v) {
        for (int i = 0; i < OPERATION_BUTTONS.length; i++) {
            if (OPERATION_BUTTONS[i] == v.getId()) select(Operation.values()[i]);
        }
    }

    private void select(Operation selected) {
        operation = selected;
        for (int i = 0; i < OPERATION_BUTTONS.length; i++) {
            findViewById(OPERATION_BUTTONS[i]).setSelected(i == selected.ordinal());
        }
    }

    // Cách 2: được gọi từ setOnClickListener trong onCreate().
    private void calculate() {
        WindowCompat.getInsetsController(getWindow(), tvResult).hide(WindowInsetsCompat.Type.ime());
        try {
            double a = Calculator.parse(etA.getText().toString());
            double b = Calculator.parse(etB.getText().toString());
            double r = Calculator.compute(a, b, operation.symbol);
            store.add(a, b, operation.symbol, r);
            showResult(Calculation.format(r), false);
            refresh();
            list.setSelection(results.size() - 1); // cuộn tới phép tính mới nhất
        } catch (IllegalArgumentException e) {
            showResult(e.getMessage(), true);
        }
    }

    private void showResult(String text, boolean error) {
        tvResult.setText(text);
        tvResult.setTextColor(getColor(error ? R.color.danger : R.color.primary));
        tvResult.setTextSize(error ? 18 : 28);
    }

    private void refresh() {
        results.clear();
        for (Calculation c : store.getAll()) results.add(c.toString());
        adapter.notifyDataSetChanged();
    }

    private void onChildResult(ActivityResult r) {
        Intent data = r.getData();
        if (r.getResultCode() != RESULT_OK || data == null) return;
        if (DetailActivity.ACTION_DELETE.equals(data.getStringExtra(DetailActivity.EXTRA_ACTION))) {
            store.delete(data.getLongExtra("id", -1));
            refresh();
        } else {
            etA.setText(Calculation.format(data.getDoubleExtra("numberA", 0)));
            etB.setText(Calculation.format(data.getDoubleExtra("numberB", 0)));
            select(Operation.fromSymbol(data.getStringExtra("operation")));
            tvResult.setText("");
        }
    }
}
