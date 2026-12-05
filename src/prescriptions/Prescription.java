package prescriptions;

import database.Table;

public class Prescription {
    public static final Table TABLE = new Table("Prescription", "prescription_id",
            "appointment_id:ref=Appointment",
            "patient_id:ref=PatientProfile",
            "doctor_id:ref=Doctor",
            "diagnosis:text",
            "medicines:text",
            "dosage_instructions:text",
            "prescribed_date:date",
            "follow_up_date:date?");
}
