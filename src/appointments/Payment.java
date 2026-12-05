package appointments;

import database.Table;

public class Payment {
    public static final Table TABLE = new Table("Payment", "payment_id",
            "user_id:ref=UserRegistration",
            "amount:number",
            "payment_method:text",
            "transaction_id:text",
            "status:text",
            "related_appointment:ref=Appointment",
            "payment_date:date");
}
