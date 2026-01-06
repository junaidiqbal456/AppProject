package com.example.digitaltokensystem; // Must match your app package

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class QueueAdapter extends RecyclerView.Adapter<QueueAdapter.ViewHolder> {

    private ArrayList<TokenModel> tokenList;

    // Constructor
    public QueueAdapter(ArrayList<TokenModel> tokenList) {
        this.tokenList = tokenList;
    }

    // ViewHolder class to hold references to views
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvToken, tvPatient, tvStatus;

        public ViewHolder(View itemView) {
            super(itemView);
            tvToken = itemView.findViewById(R.id.tvToken);
            tvPatient = itemView.findViewById(R.id.tvPatient);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.queue_item, parent, false); // make sure queue_item.xml exists
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        TokenModel token = tokenList.get(position);
        holder.tvToken.setText("Token: " + token.getTokenNo());
        holder.tvPatient.setText("Patient: " + token.getPatientName());
        holder.tvStatus.setText("Status: " + token.getStatus());
    }

    @Override
    public int getItemCount() {
        return tokenList.size();
    }

    // Methods to update the token list dynamically
    public void updateList(ArrayList<TokenModel> newList) {
        tokenList = newList;
        notifyDataSetChanged();
    }
}
