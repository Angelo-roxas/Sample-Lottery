package com.example.sample_lottery.ui.event;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sample_lottery.R;
import com.example.sample_lottery.models.Event;
import com.example.sample_lottery.services.DatabaseService;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class EventListActivity extends AppCompatActivity implements EventAdapter.OnEventClickListener {
    private static final String TAG = "EventListActivity";
    
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private EventAdapter adapter;
    private DatabaseService databaseService;
    private List<Event> events;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_list);
        
        initializeViews();
        loadEvents();
    }
    
    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        
        events = new ArrayList<>();
        adapter = new EventAdapter(events, this);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        
        databaseService = new DatabaseService();
    }
    
    private void loadEvents() {
        progressBar.setVisibility(View.VISIBLE);
        
        databaseService.getAllEvents(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(Task<QuerySnapshot> task) {
                progressBar.setVisibility(View.GONE);
                
                if (task.isSuccessful()) {
                    events.clear();
                    for (DocumentSnapshot document : task.getResult()) {
                        Event event = document.toObject(Event.class);
                        if (event != null) {
                            event.setEventId(document.getId());
                            events.add(event);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    
                    if (events.isEmpty()) {
                        Toast.makeText(EventListActivity.this, "No events available", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "Error getting events", task.getException());
                    Toast.makeText(EventListActivity.this, "Failed to load events", Toast.LENGTH_LONG).show();
                }
            }
        });
    }
    
    @Override
    public void onEventClick(Event event) {
        Intent intent = new Intent(this, EventDetailActivity.class);
        intent.putExtra("eventId", event.getEventId());
        startActivity(intent);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh events when returning to this activity
        loadEvents();
    }
}


