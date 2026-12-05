# CampusBooking — архитектурный детектив

Java-проект для практической работы по паттернам проектирования. CampusBooking бронирует аудитории с учётом типа мероприятия, оборудования, расписания и уже созданных броней.

## Запуск

Понадобятся JDK 17 или новее и Maven 3.9+. Откройте корень репозитория в IDE как Maven-проект или выполните:

```bash
mvn test
mvn -q -DskipTests package
java -cp target/classes ru.edu.campus.App
java -cp target/classes ru.edu.campus.App legacy hybrid
java -cp target/classes ru.edu.campus.App modern hybrid
```

Первый запуск приложения создаёт исходные брони в A101, D401 и B201. Два запуска HYBRID показывают одинаковый результат для 1 декабря 2026 года. A101 доступна в 11:00–12:00. В 09:30–10:00 она занята по расписанию, поэтому выбирается E201.

Без Maven можно запустить `sh scripts/run.sh modern hybrid` на Linux/macOS или `scripts\run.bat modern hybrid` в Windows. Для прогона JUnit используйте Maven.

## Паттерны

- **Strategy.** `RoomSelectionPolicy` задаёт правило пригодности комнаты. `RoomPolicies.standard()` сопоставляет типы мероприятий с отдельными правилами. Для нового типа добавьте значение `EventType`, определите правило и зарегистрируйте его в наборе политик. Оформление брони остаётся в `BookingService`.
- **Adapter.** `LegacyTimetableAdapter` и `ModernTimetableAdapter` приводят данные двух API к контракту `Timetable`. Источник выбирается в `App`, а пересечения проверяются в одном месте.
- `ReceiptFormatter` формирует квитанцию одной операцией. Текущий формат стабилен и дополнительного паттерна не требует.

[Отчёт для Obsidian](docs/Отчёт.md) · [Отчёт в PDF](docs/Отчёт.pdf)
