package com.example.lab3layoutui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {
    private HistoryStore store;
    private CalculationAdapter adapter;
    private TextView tvCount;
    private View btnClear;

    private final ActivityResultLauncher<Intent> detailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::onDetailResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        store = HistoryStore.get(this);
        adapter = new CalculationAdapter(this, store.getAll());
        tvCount = findViewById(R.id.tvCount);
        btnClear = findViewById(R.id.btnClear);
        ListView list = findViewById(R.id.lvHistory);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.tvEmpty));

        list.setOnItemClickListener((p, row, pos, rowId) ->
                detailLauncher.launch(DetailActivity.newIntent(this, adapter.getItem(pos))));
        list.setOnItemLongClickListener((p, row, pos, rowId) -> {
            long id = adapter.getItem(pos).id;
            confirm(R.string.confirm_delete, () -> store.delete(id));
            return true;
        });
        btnClear.setOnClickListener(v ->
                confirm(R.string.confirm_clear, store::clear));
        refresh();
    }

    private void onDetailResult(ActivityResult r) {
        Intent data = r.getData();
        if (r.getResultCode() != RESULT_OK || data == null) return;
        if (DetailActivity.ACTION_DELETE.equals(data.getStringExtra(DetailActivity.EXTRA_ACTION))) {
            store.delete(data.getLongExtra("id", -1));
            refresh();
        } else {
            // "Dùng lại": chuyển tiếp dữ liệu về MainActivity.
            setResult(RESULT_OK, data);
            finish();
        }
    }

    private void refresh() {
        adapter.notifyDataSetChanged();
        int count = store.getAll().size();
        tvCount.setText(getResources().getQuantityString(R.plurals.record_count, count, count));
        btnClear.setEnabled(count > 0);
    }

    private void confirm(int message, Runnable action) {
        new AlertDialog.Builder(this).setMessage(message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> { action.run(); refresh(); })
                .show();
    }
}
