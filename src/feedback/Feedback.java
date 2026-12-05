package feedback;

import database.Table;

public class Feedback {
    public static final Table TABLE = new Table("Feedback", "feedback_id",
            "patient_id:ref=PatientProfile",
            "doctor_id:ref=Doctor",
            "rating:number",
            "comments:text?",
            "feedback_date:text");
}
