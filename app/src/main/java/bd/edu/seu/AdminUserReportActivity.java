package bd.edu.seu;

import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;
import bd.edu.seu.models.BmiRecord;

public class AdminUserReportActivity extends AppCompatActivity {

    private ArrayList<String> reports;
    private ArrayList<String> recordKeys;
    private ArrayAdapter<String> adapter;
    private String targetUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user_report);

        targetUid = getIntent().getStringExtra("TARGET_UID");
        String name = getIntent().getStringExtra("TARGET_NAME");

        TextView title = findViewById(R.id.tvReportTitle);
        ListView listView = findViewById(R.id.lvReportList);
        Button btnGoBack = findViewById(R.id.btnGoBack);

        // Handle missing name
        if (title != null) {
            if (name != null) {
                title.setText(name + "\n(Long Press to Delete)");
            } else {
                title.setText("History\n(Long Press to Delete)");
                if (targetUid != null) fetchUserName(targetUid, title);
            }
        }

        reports = new ArrayList<>();
        recordKeys = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, reports);
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.tvEmptyReport));

        loadHistory();

        // Go Back Button Logic
        if (btnGoBack != null) {
            btnGoBack.setOnClickListener(v -> finish());
        }

        // Delete Listener
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            showDeleteDialog(position);
            return true;
        });
    }

    private void fetchUserName(String uid, TextView titleView) {
        FirebaseDatabase.getInstance().getReference("users").child(uid).child("name")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String fetchedName = snapshot.getValue(String.class);
                            if (titleView != null && fetchedName != null) {
                                titleView.setText(fetchedName + "\n(Long Press to Delete)");
                            }
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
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
                        java.util.List<BmiRecord> records = new ArrayList<>();
                        java.util.List<String> keys = new ArrayList<>();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            BmiRecord rec = child.getValue(BmiRecord.class);
                            if (rec != null && child.getKey() != null) {
                                records.add(rec);
                                keys.add(child.getKey());
                            }
                        }
                        java.util.List<Integer> order = new ArrayList<>();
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
                                    + "
BMI: " + String.format(Locale.US, "%.2f", rec.getBmi())
                                    + " (" + status + ")"
                                    + "
BMR: " + String.format(Locale.US, "%.0f kcal/day", rec.getBmr())
                                    + "
Tip: " + tips);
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