package notifications;

import database.Table;

public class Notification {
    public static final Table TABLE = new Table("Notification", "notification_id",
            "user_id:ref=UserRegistration",
            "title:text",
            "message:text",
            "notification_type:text",
            "is_read:bool",
            "created_at:datetime-local");
}
