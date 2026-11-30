package com.example.haikal_individual;

// Import required Android database classes.
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// DatabaseHelper manages all local database operations.
public class DataHelper extends SQLiteOpenHelper {

    // Database information.
    private static final String DATABASE_NAME = "ElectricityBill.db";
    private static final int DATABASE_VERSION = 1;

    // Table and column names.
    private static final String TABLE_BILLS = "bills";

    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNITS = "units";
    private static final String COL_TOTAL = "total_charges";
    private static final String COL_REBATE = "rebate_percentage";
    private static final String COL_FINAL = "final_cost";

    // Constructor.
    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create the database table.
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT, "
                + COL_UNITS + " INTEGER, "
                + COL_TOTAL + " REAL, "
                + COL_REBATE + " REAL, "
                + COL_FINAL + " REAL)";

        db.execSQL(createTable);
    }

    // Handle database version upgrades.
    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // Insert a new electricity bill record.
    public long insertBill(
            String month,
            int units,
            double totalCharges,
            double rebatePercentage,
            double finalCost
    ) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        // Store all bill information.
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebatePercentage);
        values.put(COL_FINAL, finalCost);

        // Insert the record and return its ID.
        long result = db.insert(TABLE_BILLS, null, values);

        db.close();

        return result;
    }

    // Retrieve all electricity bill records.
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }

    // Retrieve one electricity bill using its ID.
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    // Update an existing electricity bill.
    public int updateBill(
            int id,
            String month,
            int units,
            double totalCharges,
            double rebatePercentage,
            double finalCost
    ) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebatePercentage);
        values.put(COL_FINAL, finalCost);

        // Update the selected record.
        int result = db.update(
                TABLE_BILLS,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result;
    }

    // Delete an electricity bill record.
    public int deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_BILLS,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result;
    }
}
