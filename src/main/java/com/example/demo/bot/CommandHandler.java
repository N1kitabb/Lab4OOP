package com.example.demo.bot;
import org.springframework.stereotype.Component;

@Component
public class CommandHandler {

    public String handle(String messageText, Long chatId) {
        if (messageText.equals("/start")) {
            return "Привет! Я бот расписания ЛЭТИ.\n" +
                    "Доступные команды:\n" +
                    "/near_lesson <ГРУППА> - ближайшее занятие\n" +
                    "/tomorrow <ГРУППА> - расписание на завтра\n" +
                    "/all <ЧЕТ/НЕЧЕТ> <ГРУППА> - расписание на неделю";
        }

        else if (messageText.startsWith("/near_lesson")) {
            // Извлекаем группу (все, что после команды)
            String group = messageText.replace("/near_lesson", "").trim();
            if (group.isEmpty()) {
                return "Пожалуйста, укажите номер группы. Пример: /near_lesson 5351";
            }
            return "Ближайшее занятие для группы " + group + " (Функционал в разработке)";
        }

        else if (messageText.startsWith("/tomorrow")) {
            String group = messageText.replace("/tomorrow", "").trim();
            if (group.isEmpty()) {
                return "Пожалуйста, укажите номер группы. Пример: /tomorrow 5351";
            }
            return "Расписание на завтра для группы " + group + " (Функционал в разработке)";
        }

        else if (messageText.startsWith("/all")) {
            String[] args = messageText.split(" ");
            if (args.length < 3) {
                return "Пожалуйста, укажите четность и номер группы. Пример: /all even 5351";
            }
            String week = args[1];
            String group = args[2];
            return "Расписание на неделю (" + week + ") для группы " + group + " (Функционал в разработке)";
        }

        else {
            return "Неизвестная команда. Напишите /start для списка команд.";
        }
    }
}