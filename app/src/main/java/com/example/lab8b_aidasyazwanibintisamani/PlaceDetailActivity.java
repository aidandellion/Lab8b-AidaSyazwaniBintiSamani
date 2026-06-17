package com.example.lab8b_aidasyazwanibintisamani;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import org.json.JSONArray;
import org.json.JSONObject;

public class PlaceDetailActivity extends AppCompatActivity {

    private static final String API_KEY = "AIzaSyDr64tr-Y3YopYDi7PmbUou96Q0o3wSYlI";

    ImageView imagePlace;
    TextView txtName, txtAddress, txtPhone, txtRating, txtWebsite, txtOpenNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        imagePlace = findViewById(R.id.imagePlace);
        txtName = findViewById(R.id.txtName);
        txtAddress = findViewById(R.id.txtAddress);
        txtPhone = findViewById(R.id.txtPhone);
        txtRating = findViewById(R.id.txtRating);
        txtWebsite = findViewById(R.id.txtWebsite);
        txtOpenNow = findViewById(R.id.txtOpenNow);

        String placeId = getIntent().getStringExtra("place_id");

        if (placeId != null) {
            fetchPlaceDetails(placeId);
        }
    }

    private void fetchPlaceDetails(String placeId) {
        String url = "https://maps.googleapis.com/maps/api/place/details/json?" +
                "place_id=" + placeId +
                "&fields=name,formatted_address,formatted_phone_number,rating,website,opening_hours,photos,geometry" +
                "&key=" + API_KEY;

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject result = response.getJSONObject("result");

                        // Name
                        String name = result.optString("name", "N/A");
                        txtName.setText(name);

                        // Address
                        String address = result.optString("formatted_address", "N/A");
                        txtAddress.setText(address);
                        txtAddress.setOnClickListener(v -> {
                            try {
                                JSONObject geometry = result.getJSONObject("geometry");
                                JSONObject loc = geometry.getJSONObject("location");
                                double lat = loc.getDouble("lat");
                                double lng = loc.getDouble("lng");
                                Uri gmmIntentUri = Uri.parse("google.navigation:q=" + lat + "," + lng);
                                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                                mapIntent.setPackage("com.google.android.apps.maps");
                                startActivity(mapIntent);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });

                        // Phone
                        String phone = result.optString("formatted_phone_number", "N/A");
                        txtPhone.setText(phone);
                        txtPhone.setOnClickListener(v -> {
                            Intent callIntent = new Intent(Intent.ACTION_DIAL);
                            callIntent.setData(Uri.parse("tel:" + phone));
                            startActivity(callIntent);
                        });

                        // Rating
                        double rating = result.optDouble("rating", Double.NaN);
                        txtRating.setText("Rating: " + rating);

                        // Website
                        String website = result.optString("website", "N/A");
                        txtWebsite.setText(website);
                        txtWebsite.setOnClickListener(v -> {
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(website));
                            startActivity(browserIntent);
                        });

                        // Opening hours
                        if (result.has("opening_hours")) {
                            JSONObject hours = result.getJSONObject("opening_hours");
                            boolean openNow = hours.optBoolean("open_now", false);
                            txtOpenNow.setText(openNow ? "Open Now" : "Closed");
                            txtOpenNow.setTextColor(openNow ?
                                    getResources().getColor(android.R.color.holo_green_dark) :
                                    getResources().getColor(android.R.color.holo_red_dark));
                        } else {
                            txtOpenNow.setText("Hours not available");
                        }

                        // Photo
                        if (result.has("photos")) {
                            JSONArray photos = result.getJSONArray("photos");
                            String photoRef = photos.getJSONObject(0).getString("photo_reference");
                            String photoUrl = "https://maps.googleapis.com/maps/api/place/photo?" +
                                    "maxwidth=800&photoreference=" + photoRef + "&key=" + API_KEY;
                            Glide.with(this).load(photoUrl).into(imagePlace);
                        }

                    } catch (Exception e) {
                        Toast.makeText(this, "Error loading details", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Request failed", Toast.LENGTH_SHORT).show());

        queue.add(request);
    }
}