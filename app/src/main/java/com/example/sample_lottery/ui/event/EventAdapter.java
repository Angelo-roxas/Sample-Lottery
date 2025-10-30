package com.example.sample_lottery.ui.event;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sample_lottery.R;
import com.example.sample_lottery.models.Event;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    private List<Event> events;
    private OnEventClickListener listener;
    
    public interface OnEventClickListener {
        void onEventClick(Event event);
    }
    
    public EventAdapter(List<Event> events, OnEventClickListener listener) {
        this.events = events;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);
        holder.bind(event);
    }
    
    @Override
    public int getItemCount() {
        return events.size();
    }
    
    class EventViewHolder extends RecyclerView.ViewHolder {
        private TextView titleText;
        private TextView descriptionText;
        private TextView dateText;
        private TextView locationText;
        private TextView priceText;
        private TextView statusText;
        private ImageView posterImage;
        
        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.titleText);
            descriptionText = itemView.findViewById(R.id.descriptionText);
            dateText = itemView.findViewById(R.id.dateText);
            locationText = itemView.findViewById(R.id.locationText);
            priceText = itemView.findViewById(R.id.priceText);
            statusText = itemView.findViewById(R.id.statusText);
            posterImage = itemView.findViewById(R.id.posterImage);
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEventClick(events.get(getAdapterPosition()));
                }
            });
        }
        
        public void bind(Event event) {
            titleText.setText(event.getTitle());
            descriptionText.setText(event.getDescription());
            
            // Format date
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());
            if (event.getEventStartDate() != null) {
                dateText.setText(dateFormat.format(event.getEventStartDate()));
            } else {
                dateText.setText("Date TBD");
            }
            
            locationText.setText(event.getLocation() != null ? event.getLocation() : "Location TBD");
            priceText.setText(String.format("$%.2f", event.getPrice()));
            
            // Set status text and color
            switch (event.getStatus()) {
                case DRAFT:
                    statusText.setText("Draft");
                    statusText.setTextColor(itemView.getContext().getColor(android.R.color.darker_gray));
                    break;
                case OPEN_FOR_REGISTRATION:
                    statusText.setText("Open for Registration");
                    statusText.setTextColor(itemView.getContext().getColor(R.color.success_color));
                    break;
                case REGISTRATION_CLOSED:
                    statusText.setText("Registration Closed");
                    statusText.setTextColor(itemView.getContext().getColor(R.color.warning_color));
                    break;
                case LOTTERY_COMPLETED:
                    statusText.setText("Lottery Completed");
                    statusText.setTextColor(itemView.getContext().getColor(R.color.info_color));
                    break;
                case EVENT_COMPLETED:
                    statusText.setText("Event Completed");
                    statusText.setTextColor(itemView.getContext().getColor(android.R.color.darker_gray));
                    break;
                case CANCELLED:
                    statusText.setText("Cancelled");
                    statusText.setTextColor(itemView.getContext().getColor(R.color.error_color));
                    break;
            }
            
            // Load poster image
            if (event.getPosterImageUrl() != null && !event.getPosterImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(event.getPosterImageUrl())
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .into(posterImage);
            } else {
                posterImage.setImageResource(R.drawable.ic_launcher_foreground);
            }
        }
    }
}


