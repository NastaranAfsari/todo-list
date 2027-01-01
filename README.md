# To Do List

<div dir="rtl">

برنامهٔ مدیریت کارهای روزانه با جاوا و رابط خط فرمان. هر کاربر پس از ورود، فهرست‌ها و کارهای خودش را مدیریت می‌کند. داده‌ها در حافظه نگهداری می‌شوند و با پایان برنامه از بین می‌روند.

- **درس:** اصول طراحی نرم‌افزار، میانترم عملی
- **دانشجو:** نسترن افسری، ۴۰۲۱۲۰۰۴
- **گزارش:** [docs/report/report.pdf](docs/report/report.pdf)

## پیش‌نیاز

- نسخهٔ ۱۷ یا بالاتر از JDK
- محیط IntelliJ IDEA (که Maven را همراه خود دارد) یا نصب جداگانهٔ Maven با نسخهٔ 3.6.3 یا بالاتر

## اجرا در IntelliJ IDEA

1. پوشهٔ پروژه را با `File > Open` باز کنید و بارگذاری Maven را بپذیرید.
2. در `File > Project Structure > Project` یک JDK نسخهٔ ۱۷ یا بالاتر انتخاب کنید.
3. در `Settings > Editor > General > Console` مقدار `Default Encoding` را `UTF-8` بگذارید.
4. کلاس `com.todolist.app.Main` را اجرا کنید.

## اجرا در خط فرمان

</div>

```
mvn package
java -jar target/todo-list.jar
```

<div dir="rtl">

در ویندوز، پیش از اجرا دستور `chcp 65001` را وارد کنید تا متن فارسی درست نمایش داده شود. بعضی نسخه‌های Command Prompt متن فارسی تایپ‌شده را درست به برنامه نمی‌رسانند. برای ورود متن فارسی، اجرا در IntelliJ IDEA پیشنهاد می‌شود.

## دادهٔ نمونه

با آرگومان <code dir="ltr">--demo</code> یک حساب نمونه ساخته می‌شود که سه کار عقب‌افتاده دارد. نام کاربری `demo` و رمز عبور `demo1234` است.

</div>

```
java -jar target/todo-list.jar --demo
```

<div dir="rtl">

برای اجرای دادهٔ نمونه در IntelliJ IDEA:

1. از `Run > Edit Configurations` یک پیکربندی `Application` بسازید.
2. کلاس اصلی را `com.todolist.app.Main` قرار دهید.
3. در کادر `Program arguments` مقدار <code dir="ltr">--demo</code> را وارد کنید.

## آزمون‌ها

</div>

```
mvn test
```

<div dir="rtl">

پروژه ۶۷ آزمون دارد. آزمون‌های سناریو (`ScenarioTest`) متن کامل کنسول را برای هر ۱۲ داستان کاربری با خروجی ثبت‌شدهٔ نسخهٔ اولیه (برچسب `v0.1.0`) مقایسه می‌کنند.

## ساختار پروژه

</div>

```
todo-list
├── pom.xml
├── docs
│   ├── report                   project report (PDF)
│   └── diagrams                 PlantUML sources and images
│       ├── domain-stories
│       ├── domain-model
│       ├── uml
│       └── style
└── src
    ├── main/java/com/todolist
    │   ├── app                  start-up, wiring of objects, sample data
    │   ├── cli                  menus, input and output
    │   ├── service              use cases and business rules
    │   ├── repository           storage contracts (interfaces)
    │   │   └── memory           in-memory implementations
    │   ├── security             password hashing
    │   ├── model                entities and value objects
    │   └── exception            errors shared by the layers
    └── test
        ├── java/com/todolist    unit, contract, scenario and dependency tests
        └── resources/scenarios  input and expected output of each user story
```

<div dir="rtl">

وابستگی لایه‌ها یک‌طرفه است: `cli` فقط سرویس‌ها را صدا می‌زند، `service` فقط واسط‌های `repository` را می‌شناسد و پیاده‌سازی‌ها تنها در `app` انتخاب می‌شوند.

## نمودارها

منبع نمودارها فایل‌های <code dir="ltr">.puml</code> در پوشهٔ `docs/diagrams` است و تصویر هر نمودار کنار منبع آن قرار دارد. برای ساخت دوبارهٔ تصویرها:

</div>

```
java -jar plantuml.jar -tpng "docs/diagrams/**/*.puml"
```
