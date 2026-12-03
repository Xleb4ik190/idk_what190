# Методичка 2026: «Конференции.РФ»

1. [Создание базы данных](<создание базы данных.md>)
2. [Создание backend](<создание бекенда.md>)
3. [Создание web-приложения](<создание веб-приложения.md>) (вход, регистрация, мои заявки, создание заявки, админ-панель)

## Файлы

- [rf_conferences.sql](rf_conferences.sql): таблицы и справочники
- [rf_admin.sql](rf_admin.sql): администратор (`Conf2027` / `Demo77`)
- `media/`, `media2/`, `media3/`: картинки для методичек

## Адреса

- API: `http://localhost:5064`
- Swagger: `http://localhost:5064/swagger`
- Сайт: `http://localhost:5173`

## Запуск

```bash
cd Api
dotnet run --launch-profile http
```

```bash
cd Web
npm run dev
```
