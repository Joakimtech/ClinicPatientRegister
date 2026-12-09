package com.example.clinicpatientregister;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    public interface OnPatientClickListener {
        void onPatientClick(Patient patient);
    }

    private final List<Patient> patientList;
    private final OnPatientClickListener listener;

    public PatientAdapter(List<Patient> patientList, OnPatientClickListener listener) {
        this.patientList = patientList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_patient, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        Patient patient = patientList.get(position);
        holder.tvIdAndName.setText(patient.getPatientId() + " - " + patient.getFullName());
        holder.tvDetails.setText(patient.getGender() + " | Age: " + patient.getAge() + " | Phone: " + patient.getPhone());
        String status = patient.isAdmitted() ? "Admitted" : "Not Admitted";
        holder.tvWardAndStatus.setText("Ward: " + patient.getWard() + " | Status: " + status);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPatientClick(patient);
            }
        });
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView tvIdAndName, tvDetails, tvWardAndStatus;

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIdAndName = itemView.findViewById(R.id.tvIdAndName);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            tvWardAndStatus = itemView.findViewById(R.id.tvWardAndStatus);
        }
    }
}