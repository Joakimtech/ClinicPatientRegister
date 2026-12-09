package com.example.clinicpatientregister;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText etPatientId, etFullName, etAge, etPhone;
    private RadioGroup rgGender;
    private Spinner spWard, spFilterWard;
    private SwitchCompat swAdmitted, swShowAdmittedOnly;
    private Button btnSearch, btnCreate, btnUpdate, btnDelete, btnClear;
    private RecyclerView rvPatients;

    private FirebaseFirestore db;
    private CollectionReference patientsRef;
    private PatientAdapter adapter;
    private final List<Patient> patientList = new ArrayList<>();
    private ListenerRegistration patientsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        patientsRef = db.collection("patients");

        initViews();
        setupRecyclerView();
        setupFilters();
        listenToPatientsRealtime();

        btnSearch.setOnClickListener(v -> searchPatientById());
        btnCreate.setOnClickListener(v -> createPatient());
        btnUpdate.setOnClickListener(v -> updatePatient());
        btnDelete.setOnClickListener(v -> confirmDeletePatient());
        btnClear.setOnClickListener(v -> clearForm());
    }

    private void initViews() {
        etPatientId = findViewById(R.id.etPatientId);
        etFullName = findViewById(R.id.etFullName);
        rgGender = findViewById(R.id.rgGender);
        etAge = findViewById(R.id.etAge);
        etPhone = findViewById(R.id.etPhone);
        spWard = findViewById(R.id.spWard);
        swAdmitted = findViewById(R.id.swAdmitted);

        spFilterWard = findViewById(R.id.spFilterWard);
        swShowAdmittedOnly = findViewById(R.id.swShowAdmittedOnly);

        btnSearch = findViewById(R.id.btnSearch);
        btnCreate = findViewById(R.id.btnCreate);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnClear = findViewById(R.id.btnClear);

        rvPatients = findViewById(R.id.rvPatients);
    }

    private void setupRecyclerView() {
        rvPatients.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PatientAdapter(patientList, this::populateForm);
        rvPatients.setAdapter(adapter);
    }

    private void setupFilters() {
        spFilterWard.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                listenToPatientsRealtime();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        swShowAdmittedOnly.setOnCheckedChangeListener((buttonView, isChecked) -> listenToPatientsRealtime());
    }

    private void listenToPatientsRealtime() {
        if (patientsListener != null) {
            patientsListener.remove();
        }

        Query query = patientsRef;

        if (spFilterWard != null && spFilterWard.getSelectedItem() != null) {
            String selectedWard = spFilterWard.getSelectedItem().toString();
            if (!"All Wards".equals(selectedWard)) {
                query = query.whereEqualTo("ward", selectedWard);
            }
        }

        if (swShowAdmittedOnly != null && swShowAdmittedOnly.isChecked()) {
            query = query.whereEqualTo("admitted", true);
        }

        patientsListener = query.addSnapshotListener((snapshots, error) -> {
            if (error != null) {
                Toast.makeText(this, "Error loading patients: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }
            if (snapshots != null) {
                patientList.clear();
                for (DocumentSnapshot doc : snapshots.getDocuments()) {
                    Patient patient = doc.toObject(Patient.class);
                    if (patient != null) {
                        if (TextUtils.isEmpty(patient.getPatientId())) {
                            patient.setPatientId(doc.getId());
                        }
                        patientList.add(patient);
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void searchPatientById() {
        String patientId = etPatientId.getText().toString().trim().toUpperCase();
        if (!patientId.matches("^P\\d{4}$")) {
            etPatientId.setError("Enter a valid ID (e.g. P0001)");
            etPatientId.requestFocus();
            return;
        }

        patientsRef.document(patientId).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        Patient patient = snapshot.toObject(Patient.class);
                        if (patient != null) {
                            if (TextUtils.isEmpty(patient.getPatientId())) {
                                patient.setPatientId(snapshot.getId());
                            }
                            populateForm(patient);
                            Toast.makeText(this, "Loaded " + patientId, Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "No patient found with ID " + patientId, Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Search failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }

    private void createPatient() {
        String patientId = etPatientId.getText().toString().trim().toUpperCase();
        String fullName = etFullName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String ward = spWard.getSelectedItem().toString();
        boolean admitted = swAdmitted.isChecked();

        if (!patientId.matches("^P\\d{4}$")) {
            etPatientId.setError("ID must be 'P' followed by 4 digits (e.g. P0001)");
            etPatientId.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(fullName) || fullName.length() < 3) {
            etFullName.setError("Full name must be at least 3 characters");
            etFullName.requestFocus();
            return;
        }

        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        if (selectedGenderId == -1) {
            Toast.makeText(this, "Please select a gender (Female or Male)", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton rbSelected = findViewById(selectedGenderId);
        String gender = rbSelected.getText().toString();

        if (TextUtils.isEmpty(ageStr)) {
            etAge.setError("Age is required (0 - 120)");
            etAge.requestFocus();
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            etAge.setError("Enter a valid number");
            etAge.requestFocus();
            return;
        }
        if (age < 0 || age > 120) {
            etAge.setError("Age must be between 0 and 120");
            etAge.requestFocus();
            return;
        }

        if (!phone.matches("^(07|01)\\d{8}$")) {
            etPhone.setError("Phone must be 10 digits starting with 07 or 01");
            etPhone.requestFocus();
            return;
        }

        DocumentReference docRef = patientsRef.document(patientId);
        docRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                etPatientId.setError("Patient ID already exists");
                etPatientId.requestFocus();
                Toast.makeText(this, "Duplicate ID: " + patientId + " already exists", Toast.LENGTH_SHORT).show();
            } else {
                Patient patient = new Patient(patientId, fullName, gender, age, phone, ward, admitted);
                docRef.set(patient)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Patient " + patientId + " registered", Toast.LENGTH_SHORT).show();
                            clearForm();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Failed to register: " + e.getMessage(), Toast.LENGTH_LONG).show()
                        );
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error checking ID: " + e.getMessage(), Toast.LENGTH_LONG).show()
        );
    }

    private void updatePatient() {
        String patientId = etPatientId.getText().toString().trim().toUpperCase();
        String phone = etPhone.getText().toString().trim();
        String ward = spWard.getSelectedItem().toString();
        boolean admitted = swAdmitted.isChecked();

        if (!patientId.matches("^P\\d{4}$")) {
            etPatientId.setError("Enter a valid ID (e.g. P0001) to update");
            etPatientId.requestFocus();
            return;
        }

        if (!phone.matches("^(07|01)\\d{8}$")) {
            etPhone.setError("Phone must be 10 digits starting with 07 or 01");
            etPhone.requestFocus();
            return;
        }

        DocumentReference docRef = patientsRef.document(patientId);
        docRef.get().addOnSuccessListener(snapshot -> {
            if (!snapshot.exists()) {
                Toast.makeText(this, "Patient " + patientId + " does not exist", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> updates = new HashMap<>();
            updates.put("phone", phone);
            updates.put("ward", ward);
            updates.put("admitted", admitted);

            docRef.update(updates)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Updated " + patientId, Toast.LENGTH_SHORT).show();
                        clearForm();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error checking patient: " + e.getMessage(), Toast.LENGTH_LONG).show()
        );
    }

    private void confirmDeletePatient() {
        String patientId = etPatientId.getText().toString().trim().toUpperCase();
        if (!patientId.matches("^P\\d{4}$")) {
            etPatientId.setError("Enter a valid ID (e.g. P0001) to delete");
            etPatientId.requestFocus();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Patient")
                .setMessage("Are you sure you want to delete patient " + patientId + "?")
                .setPositiveButton("Delete", (dialog, which) -> deletePatient(patientId))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deletePatient(String patientId) {
        DocumentReference docRef = patientsRef.document(patientId);
        docRef.get().addOnSuccessListener(snapshot -> {
            if (!snapshot.exists()) {
                Toast.makeText(this, "Patient " + patientId + " does not exist", Toast.LENGTH_SHORT).show();
                return;
            }

            docRef.delete()
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Deleted " + patientId, Toast.LENGTH_SHORT).show();
                        clearForm();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error checking patient: " + e.getMessage(), Toast.LENGTH_LONG).show()
        );
    }

    private void populateForm(Patient patient) {
        etPatientId.setText(patient.getPatientId());
        etFullName.setText(patient.getFullName());

        if ("Female".equalsIgnoreCase(patient.getGender())) {
            rgGender.check(R.id.rbFemale);
        } else if ("Male".equalsIgnoreCase(patient.getGender())) {
            rgGender.check(R.id.rbMale);
        } else {
            rgGender.clearCheck();
        }

        etAge.setText(String.valueOf(patient.getAge()));
        etPhone.setText(patient.getPhone());

        for (int i = 0; i < spWard.getCount(); i++) {
            if (spWard.getItemAtPosition(i).toString().equals(patient.getWard())) {
                spWard.setSelection(i);
                break;
            }
        }

        swAdmitted.setChecked(patient.isAdmitted());
    }

    private void clearForm() {
        etPatientId.setText("");
        etPatientId.setError(null);
        etFullName.setText("");
        etFullName.setError(null);
        rgGender.clearCheck();
        etAge.setText("");
        etAge.setError(null);
        etPhone.setText("");
        etPhone.setError(null);
        spWard.setSelection(0);
        swAdmitted.setChecked(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (patientsListener != null) {
            patientsListener.remove();
        }
    }
}