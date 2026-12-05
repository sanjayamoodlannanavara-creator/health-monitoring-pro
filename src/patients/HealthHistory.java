package patients;

import database.Table;

public class HealthHistory {
    public static final Table TABLE = new Table("HealthHistory", "history_id",
            "patient_id:ref=PatientProfile",
            "condition:text",
            "diagnosed_date:date",
            "treatment_given:text",
            "treating_doctor:ref=Doctor",
            "recovery_status:text",
            "notes:text?");
}
