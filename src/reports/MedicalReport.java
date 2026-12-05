package reports;

import database.Table;

public class MedicalReport {
    public static final Table TABLE = new Table("MedicalReport", "report_id",
            "patient_id:ref=PatientProfile",
            "doctor_id:ref=Doctor",
            "report_type:text",
            "description:text",
            "report_file:text?",
            "report_date:date");
}
