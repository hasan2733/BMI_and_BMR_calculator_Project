package bd.edu.seu;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import bd.edu.seu.models.BmiRecord;

public class AdminUserReportActivity extends AppCompatActivity {

    private String targetUid;
    private final List<String> reports = new ArrayList<>();
    private final List<String> recordKeys = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user_report);

        targetUid = getIntent().getStringExtra("target_uid");
        String name = getIntent().getStringExtra("target_name");

        TextView title = findViewById(R.id.tvAdminReportTitle);
        if (name == null || name.trim().isEmpty()) {
            title.setText("User Report");
        } else {
            title.setText(name + "\n(Long Press to Delete)");
        }

        ListView listView = findViewById(R.id.lvAdminReports);
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                reports
        );
        listView.setAdapter(adapter);

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            if (!recordKeys.isEmpty() && position < recordKeys.size()) {
                showDeleteDialog(position);
            }
            return true;
        });

        findViewById(R.id.btnAdminReportBack).setOnClickListener(v -> finish());

        loadHistory();
    }

    private void loadHistory() {
        if (targetUid == null) {
            reports.add("No user selected.");
            adapter.notifyDataSetChanged();
            return;
        }

        FirebaseDatabase.getInstance().getReference("history").child(targetUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        reports.clear();
                        recordKeys.clear();

                        List<BmiRecord> records = new ArrayList<>();
                        List<String> keys = new ArrayList<>();

                        for (DataSnapshot child : snapshot.getChildren()) {
                            BmiRecord rec = child.getValue(BmiRecord.class);
                            if (rec != null && child.getKey() != null) {
                                records.add(rec);
                                keys.add(child.getKey());
                            }
                        }

                        List<Integer> order = new ArrayList<>();
                        for (int i = 0; i < records.size(); i++) order.add(i);
                        order.sort(Comparator.comparingLong(
                                i -> -records.get(i).getTimestamp()));

                        SimpleDateFormat format =
                                new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US);

                        for (int i : order) {
                            BmiRecord rec = records.get(i);
                            String status = rec.getSuggestion() == null
                                    ? "Unknown" : rec.getSuggestion();
                            String tips = rec.getTips() == null || rec.getTips().trim().isEmpty()
                                    ? "No tip saved." : rec.getTips();
                            reports.add(format.format(new Date(rec.getTimestamp()))
                                    + "\nBMI: " + String.format(Locale.US, "%.2f", rec.getBmi())
                                    + " (" + status + ")"
                                    + "\nBMR: " + String.format(Locale.US, "%.0f kcal/day", rec.getBmr())
                                    + "\nTip: " + tips);
                            recordKeys.add(keys.get(i));
                        }

                        if (!reports.isEmpty()) {
                            Toast.makeText(AdminUserReportActivity.this,
                                    "Tip: long press an item to delete it",
                                    Toast.LENGTH_LONG).show();
                        }

                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AdminUserReportActivity.this,
                                "Could not load history. Check your connection.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showDeleteDialog(int position) {
        if (recordKeys.isEmpty() || position >= recordKeys.size()) return;
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this history item?")
                .setPositiveButton("Delete", (dialog, which) -> deleteRecord(recordKeys.get(position)))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteRecord(String keyToDelete) {
        FirebaseDatabase.getInstance().getReference("history")
                .child(targetUid)
                .child(keyToDelete)
                .removeValue()
                .addOnSuccessListener(aVoid -> {
                    int index = recordKeys.indexOf(keyToDelete);
                    if (index >= 0) {
                        reports.remove(index);
                        recordKeys.remove(index);
                    }
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
                );
    }
}
