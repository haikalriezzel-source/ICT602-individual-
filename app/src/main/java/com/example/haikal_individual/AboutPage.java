
package com.example.haikal_individual;

// Import required Android classes.
import android.os.Bundle;
import android.text.util.Linkify;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// AboutPage displays application and student information.
public class AboutPage extends AppCompatActivity {

    // Declare interface components.
    TextView txtStudentName;
    TextView txtStudentId;
    TextView txtCourse;
    TextView txtGithub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect Java to the correct XML layout.
        setContentView(R.layout.activity_about_page);

        // Set the Activity title.
        setTitle("About Application");

        // Enable the back arrow in the title bar.
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Connect XML components.
        txtStudentName = findViewById(R.id.txtStudentName);
        txtStudentId = findViewById(R.id.txtStudentId);
        txtCourse = findViewById(R.id.txtCourse);
        txtGithub = findViewById(R.id.txtGithub);

        // Display student information.
        txtStudentName.setText("Full Name: MUHAMMAD HAIKAL BIN RIEZZEL");
        txtStudentId.setText("Student ID: 2025422746");
        txtCourse.setText("Course: CS240 (Information Technology)");

        // Set the actual GitHub repository URL.
        String githubUrl =
                "https://github.com/haikalriezzel-source/ICT602-individual-";

        // Display the GitHub URL.
        txtGithub.setText(githubUrl);

        // Make the GitHub URL clickable.
        Linkify.addLinks(txtGithub, Linkify.WEB_URLS);
    }
    // Handle clicks on the back arrow.
    @Override
    public boolean onSupportNavigateUp() {

        // Return to the previous page.
        finish();

        return true;
    }
}
