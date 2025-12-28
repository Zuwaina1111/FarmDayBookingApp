package com.example.farmdaybookingapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class BookingInfoActivity extends AppCompatActivity {

    TextView tvUserInfo, tvBookingList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_info);

        tvUserInfo = findViewById(R.id.tvUserInfo);
        tvBookingList = findViewById(R.id.tvBookingList);

        FirebaseAuth auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        // 🔹 READ USER INFO
        DatabaseReference userRef =
                FirebaseDatabase.getInstance()
                        .getReference("users")
                        .child(uid);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                String name = snapshot.child("name").getValue(String.class);
                String country = snapshot.child("country").getValue(String.class);
                String email = snapshot.child("email").getValue(String.class);

                tvUserInfo.setText(
                        "Name: " + name +
                                "\nCountry: " + country +
                                "\nEmail: " + email
                );
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(BookingInfoActivity.this,
                        "Failed to load user info",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // 🔹 READ LATEST BOOKING
        DatabaseReference bookingRef =
                FirebaseDatabase.getInstance()
                        .getReference("bookings");

        bookingRef.orderByChild("userId")
                .equalTo(uid)
                .limitToLast(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            Booking booking = snap.getValue(Booking.class);

                            tvBookingList.setText(
                                    "• Farm: " + booking.farm +
                                            "\n• Date: " + booking.date +
                                            "\n• Time: " + booking.time
                            );
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(BookingInfoActivity.this,
                                "Failed to load booking",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
