package monitoring;

import database.Table;

public class HealthAlert {
    public static final Table TABLE = new Table("HealthAlert", "alert_id",
            "patient_id:ref=PatientProfile",
            "doctor_id:ref=Doctor",
            "alert_type:text",
            "severity_level:text",
            "message:text",
            "is_resolved:bool",
            "triggered_at:datetime-local",
            "resolved_at:datetime-local?");
}
