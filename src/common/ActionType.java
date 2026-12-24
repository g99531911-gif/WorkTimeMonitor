package common;

public enum ActionType {
    LOGIN,              // Вход сотрудника в систему
    START_WORK,         // Приход на рабочее место
    START_LUNCH,        // Уход на обеденный перерыв
    END_LUNCH,          // Возврат с обеденного перерыва
    END_WORK,           // Уход с рабочего места
    CONTROL_QUESTION,   // Контрольный вопрос от сервера
    CONTROL_ANSWER,     // Ответ сотрудника на контрольный вопрос
    SERVER_RESPONSE     // Подтверждение или уведомление от сервера
}
