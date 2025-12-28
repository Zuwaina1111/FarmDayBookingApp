package com.example.farmdaybookingapp;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import java.util.Calendar;

// 🔥 Firebase imports
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.auth.FirebaseAuth;

public class BookingActivity extends AppCompatActivity {

    Spinner farmSpinner;
    TextView tvDate, tvTime;
    Button btnBook;

    String selectedDate = "", selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        farmSpinner = findViewById(R.id.farmSpinner);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        btnBook = findViewById(R.id.btnBook);

        // Farms list
        String[] farms = {
                "Green Valley Farm",
                "Sunny Acres Farm",
                "Mountain View Farm",
                "Palm Oasis Farm"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                farms
        );
        farmSpinner.setAdapter(adapter);

        // 📅 Date Picker
        tvDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        selectedDate = day + "/" + (month + 1) + "/" + year;
                        tvDate.setText(selectedDate);
                    },
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        // ⏰ Time Picker
        tvTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this,
                    (view, hour, minute) -> {
                        selectedTime = hour + ":" + minute;
                        tvTime.setText(selectedTime);
                    },
                    c.get(Calendar.HOUR_OF_DAY),
                    c.get(Calendar.MINUTE),
                    true
            ).show();
        });

        // ✅ CONFIRM BOOKING → SAVE TO FIREBASE
        btnBook.setOnClickListener(v -> {

            if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
                Toast.makeText(this,
                        "Please select date and time",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔥 Firebase Auth (current user)
            FirebaseAuth auth = FirebaseAuth.getInstance();

            if (auth.getCurrentUser() == null) {
                Toast.makeText(this,
                        "User not logged in",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔥 Firebase Database reference
            DatabaseReference dbRef =
                    FirebaseDatabase.getInstance().getReference("bookings");

            // Generate unique booking ID
            String bookingId = dbRef.push().getKey();

            // Create booking object
            Booking booking = new Booking(
                    auth.getCurrentUser().getUid(),
                    farmSpinner.getSelectedItem().toString(),
                    selectedDate,
                    selectedTime
            );

            // Save booking to Firebase
            dbRef.child(bookingId).setValue(booking)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this,
                                "Booking saved successfully",
                                Toast.LENGTH_SHORT).show();

                        // Go to Booking Info page
                        startActivity(new Intent(
                                BookingActivity.this,
                                BookingInfoActivity.class
                        ));
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Booking failed: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show()
                    );
        });
    }
}
