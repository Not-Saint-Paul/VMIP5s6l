package lab1.presentation.cli

import java.io.PrintStream

class HelpPrinter(private val output: PrintStream) {
    fun print() {
        output.println(
            """
            |Использование: java -jar app.jar --login <login> --password <password> --action <read|write|execute> --resource <A.B.C> --volume <N>
            |
            |Параметры:
            |  -l, --login     Логин пользователя
            |  -p, --password  Пароль пользователя
            |  -a, --action    Действие над ресурсом: read, write, execute
            |  -r, --resource  Путь до ресурса (сегменты через точку, каждый <= 20 символов: A-Za-z0-9_)
            |  -v, --volume    Запрашиваемый объём ресурса (целое число >= 0)
            |  -h, --help      Показать эту справку
            |
            |Коды ответа:
            |  0 - успешное выполнение
            |  1 - запрошена справка
            |  2 - неверный пароль
            |  3 - неверный логин
            |  4 - неизвестное действие над ресурсом
            |  5 - нет доступа
            |  6 - несуществующий ресурс
            |  7 - некорректный формат ресурса или объёма
            |  8 - превышение максимального объёма
            |  9 - ошибка подключения к базе данных
            | 10 - ошибка SQL-запроса
            |127 - ошибка разбора аргументов
            """.trimMargin()
        )
    }
}
