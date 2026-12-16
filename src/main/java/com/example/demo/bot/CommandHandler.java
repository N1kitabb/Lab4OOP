package com.example.demo.bot;

import com.example.demo.model.Lesson;
import com.example.demo.service.ScheduleService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.WeekFields;
import java.util.List;

@Component
public class CommandHandler {
    private static final int DAYS_IN_WEEK = 7;
    private static final int SUNDAY_INDEX = 6;
    private static final int ODD_WEEK = 1;
    private static final int EVEN_WEEK = 2;
    private final ScheduleService scheduleService;

    public CommandHandler(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    public String handle(String messageText) {
        String[] parts = messageText.split("\\s+");
        String command = parts[0].toLowerCase();

        if (command.equals("/start")) {
            return "Привет! Я бот расписания ЛЭТИ.\n" +
                    "Команды:\n" +
                    "/near_lesson <ГРУППА> — ближайшая пара\n" +
                    "/tomorrow <ГРУППА> — на завтра\n" +
                    "/all <ГРУППА> — на неделю";
        }

        boolean isKnownCommand = command.equals("/near_lesson")
                || command.equals("/tomorrow")
                || command.equals("/all");

        if (!isKnownCommand) {
            return "Неизвестная команда. Напишите /start.";
        }

        if (parts.length < 2) {
            return "Укажите группу. Пример: " + command + " 5351";
        }

        try {
            String group = parts[1];

            if (!scheduleService.groupExists(group)) {
                return "Группа " + group + " не найдена в расписании.";
            }

            int weekOfYear = LocalDate.now().get(WeekFields.ISO.weekOfWeekBasedYear());
            int currentWeekType = (weekOfYear % 2 == 0) ? EVEN_WEEK : ODD_WEEK;

            if (command.equals("/near_lesson")) {
                int today = LocalDate.now().getDayOfWeek().getValue() - 1;
                if (today == SUNDAY_INDEX) today = 0;

                List<Lesson> lessons = scheduleService.getLessonsForDay(group, today, currentWeekType);
                LocalTime now = LocalTime.now();
                Lesson nearest = null;
                for (Lesson l : lessons) {
                    try {
                        String startTimeStr = l.getTime().split("-")[0];
                        LocalTime startTime = LocalTime.parse(startTimeStr);
                        if (startTime.isAfter(now)) {
                            nearest = l;
                            break;
                        }
                    } catch (Exception ignored) {
                    }
                }

                if (nearest == null) {
                    return "На сегодня пар больше нет (или группа не найдена).";
                }
                return "Ближайшая пара для группы " + group + ":\n  " + nearest.toString();
            }

            if (command.equals("/tomorrow")) {
                int tomorrow = LocalDate.now().plusDays(1).getDayOfWeek().getValue() - 1;
                if (tomorrow == SUNDAY_INDEX) tomorrow = 0;

                List<Lesson> lessons = scheduleService.getLessonsForDay(group, tomorrow, currentWeekType);
                if (lessons.isEmpty()) return "Нет занятий.";
                return formatLessons("Расписание на завтра для группы " + group, lessons);
            }

            if (command.equals("/all")) {
                StringBuilder sb = new StringBuilder("Расписание на неделю для " + group + ":\n\n");
                String[] dayNames = {"Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"};

                for (int i = 0; i < DAYS_IN_WEEK; i++) {
                    List<Lesson> lessons = scheduleService.getLessonsForDay(group, i, currentWeekType);
                    sb.append(dayNames[i]).append(":\n");
                    if (lessons.isEmpty()) sb.append("  — Нет занятий\n");
                    else sb.append(formatLessons("", lessons)).append("\n");
                }
                return sb.toString();
            }
        } catch (Exception e) {
            return "Ошибка при запросе к API: " + e.getMessage();
        }

        return "Неизвестная команда. Напишите /start.";
    }

    private String formatLessons(String header, List<Lesson> lessons) {
        StringBuilder sb = new StringBuilder();
        if (!header.isEmpty()) sb.append(header).append(":\n");
        for (Lesson l : lessons) {
            sb.append("  ").append(l.toString()).append("\n");
        }
        return sb.toString();
    }
}