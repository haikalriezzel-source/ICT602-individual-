package com.example.haikal_individual;

// Import required Android classes.
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

// HistoryActivity displays saved electricity bills.
public class HistoryActivity extends AppCompatActivity {

    // Declare interface components.
    ListView listViewBills;
    TextView txtEmpty;

    // Declare database helper.
    DataHelper dataHelper;

    // Store bill information for the ListView.
    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect Java to the XML layout.
        setContentView(R.layout.activity_history);

        // Set the History page title.
        setTitle("Bill History");

        // Enable the back arrow in the title bar.
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Connect XML components.
        listViewBills = findViewById(R.id.listViewBills);
        txtEmpty = findViewById(R.id.txtEmpty);

        // Initialise database helper.
        dataHelper = new DataHelper(this);

        // Initialise the arrays.
        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        // Load saved electricity bills.
        loadBills();

        // Handle clicks on individual bill records.
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {

            // Get the selected bill ID.
            int selectedBillId = billIds.get(position);

            // Open the detail page.
            Intent intent = new Intent(
                    HistoryActivity.this,
                    DetailActivity.class
            );

            // Pass the selected bill ID.
            intent.putExtra("BILL_ID", selectedBillId);

            startActivity(intent);
        });
    }

    // Method to retrieve saved bills from SQLite.
    private void loadBills() {

        // Clear previous records.
        billList.clear();
        billIds.clear();

        // Retrieve all bills from the database.
        Cursor cursor = dataHelper.getAllBills();

        // Check whether records exist.
        if (cursor != null) {

            // Read each database record.
            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month")
                );

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost")
                );

                // Store the record ID separately.
                billIds.add(id);

                // Display only month and final cost.
                String display = String.format(
                        Locale.US,
                        "%s                         RM %.2f",
                        month,
                        finalCost
                );

                billList.add(display);
            }

            // Close the database cursor.
            cursor.close();
        }

        // Create an adapter for the ListView.
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        // Attach the adapter to the ListView.
        listViewBills.setAdapter(adapter);

        // Display an empty message if no records exist.
        if (billList.isEmpty()) {

            txtEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);

        } else {

            txtEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
        }
    }

    // Reload the history whenever the page becomes visible.
    @Override
    protected void onResume() {
        super.onResume();

        if (dataHelper != null) {
            loadBills();
        }
    }
    // Handle clicks on the back arrow.
    @Override
    public boolean onSupportNavigateUp() {

        // Return to the previous activity (MainActivity).
        finish();

        return true;
    }
}
