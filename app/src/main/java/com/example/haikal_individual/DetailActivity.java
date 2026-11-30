package com.example.haikal_individual;

// Import required Android classes.
import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// DetailActivity displays, edits and deletes bill records.
public class DetailActivity extends AppCompatActivity {

    // Declare interface components.
    Spinner spinnerDetailMonth;
    EditText editDetailUnits;
    RadioGroup radioGroupDetailRebate;
    TextView txtDetailTotal;
    TextView txtDetailFinal;
    Button btnSaveChanges;
    Button btnDelete;

    // Declare database helper.
    DataHelper dataHelper;

    // Store the selected bill ID.
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect Java to the XML layout.
        setContentView(R.layout.activity_detail);

        // Connect XML components.
        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        editDetailUnits = findViewById(R.id.editDetailUnits);
        radioGroupDetailRebate = findViewById(R.id.radioGroupDetailRebate);
        txtDetailTotal = findViewById(R.id.txtDetailTotal);
        txtDetailFinal = findViewById(R.id.txtDetailFinal);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);
        btnDelete = findViewById(R.id.btnDelete);

        // Initialise database helper.
        dataHelper = new DataHelper(this);

        // Get the selected bill ID from HistoryActivity.
        billId = getIntent().getIntExtra("BILL_ID", -1);

        // Create an array containing all twelve months.
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        // Create an adapter for the month Spinner.
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDetailMonth.setAdapter(adapter);

        // Load the selected bill information.
        loadBillDetails();

        // Save changes when the button is clicked.
        btnSaveChanges.setOnClickListener(v -> updateBill());

        // Delete the bill when the button is clicked.
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    // Retrieve the selected bill from SQLite.
    private void loadBillDetails() {

        // Check whether the bill ID is valid.
        if (billId == -1) {
            Toast.makeText(
                    this,
                    "Invalid bill record.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Retrieve the selected bill.
        Cursor cursor = dataHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                // Retrieve month.
                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow("month")
                );

                // Retrieve electricity units.
                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow("units")
                );

                // Retrieve total charges.
                double totalCharges = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("total_charges")
                );

                // Retrieve rebate percentage.
                double rebate = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("rebate_percentage")
                );

                // Retrieve final cost.
                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost")
                );

                // Display the selected month.
                int monthPosition = 0;

                for (int i = 0; i < spinnerDetailMonth.getCount(); i++) {

                    if (spinnerDetailMonth.getItemAtPosition(i)
                            .toString().equals(month)) {

                        monthPosition = i;
                        break;
                    }
                }

                spinnerDetailMonth.setSelection(monthPosition);

                // Display electricity units.
                editDetailUnits.setText(String.valueOf(units));

                // Select the saved rebate percentage.
                if (rebate == 0) {
                    radioGroupDetailRebate.check(R.id.detailRebate0);

                } else if (rebate == 1) {
                    radioGroupDetailRebate.check(R.id.detailRebate1);

                } else if (rebate == 2) {
                    radioGroupDetailRebate.check(R.id.detailRebate2);

                } else if (rebate == 3) {
                    radioGroupDetailRebate.check(R.id.detailRebate3);

                } else if (rebate == 4) {
                    radioGroupDetailRebate.check(R.id.detailRebate4);

                } else if (rebate == 5) {
                    radioGroupDetailRebate.check(R.id.detailRebate5);
                }

                // Display the saved charges.
                txtDetailTotal.setText(
                        String.format(
                                java.util.Locale.US,
                                "RM %.2f",
                                totalCharges
                        )
                );

                txtDetailFinal.setText(
                        String.format(
                                java.util.Locale.US,
                                "RM %.2f",
                                finalCost
                        )
                );
            }

            // Close the database cursor.
            cursor.close();
        }
    }

    // Update an existing electricity bill.
    private void updateBill() {

        // Get the edited electricity units.
        String unitsInput = editDetailUnits.getText().toString().trim();

        // Validate empty input.
        if (unitsInput.isEmpty()) {
            editDetailUnits.setError("Please enter electricity usage.");
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsInput);

        } catch (NumberFormatException e) {
            editDetailUnits.setError("Please enter a valid number.");
            return;
        }

        // Validate electricity usage.
        if (units < 1 || units > 1000) {
            editDetailUnits.setError(
                    "Usage must be between 1 and 1000 kWh."
            );
            return;
        }

        // Get selected rebate.
        int selectedRebateId =
                radioGroupDetailRebate.getCheckedRadioButtonId();

        if (selectedRebateId == -1) {
            Toast.makeText(
                    this,
                    "Please select a rebate percentage.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Determine rebate percentage.
        double rebatePercentage = 0;

        if (selectedRebateId == R.id.detailRebate0) {
            rebatePercentage = 0;
        } else if (selectedRebateId == R.id.detailRebate1) {
            rebatePercentage = 1;
        } else if (selectedRebateId == R.id.detailRebate2) {
            rebatePercentage = 2;
        } else if (selectedRebateId == R.id.detailRebate3) {
            rebatePercentage = 3;
        } else if (selectedRebateId == R.id.detailRebate4) {
            rebatePercentage = 4;
        } else if (selectedRebateId == R.id.detailRebate5) {
            rebatePercentage = 5;
        }

        // Calculate updated electricity charges.
        double totalCharges = calculateCharges(units);

        // Calculate final cost after rebate.
        double finalCost = totalCharges -
                (totalCharges * rebatePercentage / 100.0);

        // Get the selected month.
        String month = spinnerDetailMonth.getSelectedItem().toString();

        // Update the existing database record.
        int result = dataHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        // Check whether the update was successful.
        if (result > 0) {

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to update bill.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Calculate electricity charges using progressive tariff blocks.
    private double calculateCharges(int units) {

        double charges;

        if (units <= 200) {

            charges = units * 0.218;

        } else if (units <= 300) {

            charges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return charges;
    }

    // Ask for confirmation before deleting a bill.
    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage(
                        "Are you sure you want to delete this electricity bill?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    // Delete the selected database record.
                    int result = dataHelper.deleteBill(billId);

                    if (result > 0) {

                        Toast.makeText(
                                this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {

                        Toast.makeText(
                                this,
                                "Failed to delete bill.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }
}
