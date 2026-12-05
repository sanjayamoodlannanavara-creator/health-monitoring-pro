package reminders;

import database.Table;

public class MedicationReminder {
    public static final Table TABLE = new Table("MedicationReminder", "reminder_id",
            "patient_id:ref=PatientProfile",
            "prescription_id:ref=Prescription",
            "medicine_name:text",
            "dosage:text",
            "reminder_time:time",
            "frequency:text",
            "is_active:bool",
            "start_date:date",
            "end_date:date?");
}
