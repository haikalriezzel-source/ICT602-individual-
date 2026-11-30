package com.example.haikal_individual;

// Import required Android classes.
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// MainActivity controls the main calculator screen.
public class MainActivity extends AppCompatActivity {

    // Declare the interface components.
    Spinner spinnerMonth;
    EditText editUnits;
    RadioGroup radioGroupRebate;
    Button btnCalculate;
    TextView txtTotalCharges;
    TextView txtFinalCost;

    // Declare the database helper.
    DataHelper dataHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect Java to the XML layout.
        setContentView(R.layout.activity_main);
        // Set the application title.
        setTitle("Electricity Bill Simulator");

        // Initialise the local SQLite database.
        dataHelper = new DataHelper(this);

        // Connect XML components using their IDs.
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        radioGroupRebate = findViewById(R.id.radioGroupRebate);
        btnCalculate = findViewById(R.id.btnCalculate);
        txtTotalCharges = findViewById(R.id.txtTotalCharges);
        txtFinalCost = findViewById(R.id.txtFinalCost);

        // Create an array containing all twelve months.
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        // Create an adapter to display months in the Spinner.
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        // Set the dropdown layout.
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        // Attach the adapter to the month Spinner.
        spinnerMonth.setAdapter(adapter);

        // Clear the electricity usage error when the user edits the input.
        editUnits.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                editUnits.setError(null);
            }
        });

        // Set a click listener for the Calculate button.
        btnCalculate.setOnClickListener(v -> calculateBill());
        // Connect the Bill History button.
        Button btnHistory = findViewById(R.id.btnHistory);

        // Open the Bill History page when clicked.
        btnHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });
        // Find the About button.
        Button btnAbout = findViewById(R.id.btnAbout);

        // Open the About page when clicked.
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutPage.class);
            startActivity(intent);
        });
    }

    // Method to calculate the electricity bill.
    private void calculateBill() {

        // Get the electricity units entered by the user.
        String unitsInput = editUnits.getText().toString().trim();

        // Validate empty input.
        if (unitsInput.isEmpty()) {

            editUnits.setError("Please enter electricity usage.");
            editUnits.requestFocus();

            Toast.makeText(
                    this,
                    "Electricity usage is required.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Convert the input into an integer.
        int units;

        try {
            units = Integer.parseInt(unitsInput);

        } catch (NumberFormatException e) {

            editUnits.setError("Please enter a valid number.");

            Toast.makeText(
                    this,
                    "Invalid electricity usage.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validate electricity usage between 1 and 1000 kWh.
        if (units < 1 || units > 1000) {

            editUnits.setError(
                    "Usage must be between 1 and 1000 kWh."
            );

            Toast.makeText(
                    this,
                    "Please enter between 1 and 1000 kWh.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Get the selected rebate radio button.
        int selectedRebateId =
                radioGroupRebate.getCheckedRadioButtonId();

        // Make sure a rebate option is selected.
        if (selectedRebateId == -1) {

            Toast.makeText(
                    this,
                    "Please select a rebate percentage.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Convert the selected radio button ID into a percentage.
        double rebatePercentage = 0;

        if (selectedRebateId == R.id.rebate0) {
            rebatePercentage = 0;

        } else if (selectedRebateId == R.id.rebate1) {
            rebatePercentage = 1;

        } else if (selectedRebateId == R.id.rebate2) {
            rebatePercentage = 2;

        } else if (selectedRebateId == R.id.rebate3) {
            rebatePercentage = 3;

        } else if (selectedRebateId == R.id.rebate4) {
            rebatePercentage = 4;

        } else if (selectedRebateId == R.id.rebate5) {
            rebatePercentage = 5;
        }

        // Calculate the total electricity charges.
        double totalCharges = calculateCharges(units);

        // Convert rebate percentage into decimal form.
        double rebate = rebatePercentage / 100.0;

        // Calculate the final cost after rebate.
        double finalCost = totalCharges - (totalCharges * rebate);

        // Get the selected month from the Spinner.
        String selectedMonth = spinnerMonth.getSelectedItem().toString();

        // Save the electricity bill into the SQLite database.
        long result = dataHelper.insertBill(
                selectedMonth,
                units,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        // Check whether the record was saved successfully.
        if (result == -1) {

            Toast.makeText(
                    this,
                    "Failed to save electricity bill.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Display the total charges using two decimal places.
        txtTotalCharges.setText(
                String.format(
                        java.util.Locale.US,
                        "RM %.2f",
                        totalCharges
                )
        );

        // Display the final cost using two decimal places.
        txtFinalCost.setText(
                String.format(
                        java.util.Locale.US,
                        "RM %.2f",
                        finalCost
                )
        );

        // Confirm successful calculation and database storage.
        Toast.makeText(
                this,
                "Bill calculated and saved successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Method to calculate charges using progressive tariff blocks.
    private double calculateCharges(int units) {

        double charges = 0;

        // First block: First 200 kWh.
        if (units <= 200) {

            charges = units * 0.218;

        }

        // Second block: 201 to 300 kWh.
        else if (units <= 300) {

            charges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        }

        // Third block: 301 to 600 kWh.
        else if (units <= 600) {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        }

        // Fourth block: 601 to 1000 kWh.
        else {

            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        // Return the calculated total charges.
        return charges;
    }
}
