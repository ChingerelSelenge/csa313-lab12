# F.CSA313 — Lab 12
## Model-Based Testing and Mini Model Checker

- Оюутны нэр: С.Чингэрэл
- Оюутны ID: B232270010

### Орчны мэдээлэл

#### Java хувилбар
```bash
java -version
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-deb13u1-Debian, mixed mode, sharing)
```

### Maven хувилбар
```bash
mvn -version
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.117+deb13-amd64", arch: "amd64", family: "unix"
```

## A. FSM загвар

Доорх төлөвийн диаграмм нь GumballMachine системийн боломжит төлөвүүд болон тэдгээрийн хоорондын шилжилтийг харуулна.

```mermaid
stateDiagram-v2
    [*] --> IDLE : n > 0
    [*] --> SOLD_OUT : n == 0

    IDLE --> READY : insertCoin
    IDLE --> IDLE : ejectCoin
    IDLE --> IDLE : turnCrank
    IDLE --> IDLE : refill(n > 0)

    READY --> READY : insertCoin
    READY --> IDLE : ejectCoin
    READY --> IDLE : turnCrank [gumballs > 1]
    READY --> SOLD_OUT : turnCrank [gumballs == 1]
    READY --> READY : refill(n > 0)

    SOLD_OUT --> SOLD_OUT : insertCoin
    SOLD_OUT --> SOLD_OUT : ejectCoin
    SOLD_OUT --> SOLD_OUT : turnCrank
    SOLD_OUT --> IDLE : refill(n > 0)
```

**Тайлбар:**

- `IDLE` — машин зоос хүлээн авах боломжтой төлөв.
- `READY` — зоос хийгдсэн, бохь гаргахад бэлэн төлөв.
- `SOLD_OUT` — бохь дууссан төлөв.
- `refill(n <= 0)` үйлдэл нь бүх төлөвт `false` буцааж, төлөвийг өөрчлөхгүй.

## B. Шилжилтэд суурилсан тест

### Шилжилтийн хүснэгт

| №   | Эхлэх төлөв | Үйлдэл     | Нөхцөл        | Шилжих төлөв | Тестийн метод                                 |
| --- | ----------- | ---------- | ------------- | ------------ | --------------------------------------------- |
| 1   | IDLE        | insertCoin | —             | READY        | idleInsertCoinMovesToReady                    |
| 2   | IDLE        | ejectCoin  | —             | IDLE         | idleEjectCoinIsIgnored                        |
| 3   | IDLE        | turnCrank  | —             | IDLE         | idleTurnCrankIsIgnored                        |
| 4   | IDLE        | refill(n)  | n > 0         | IDLE         | idleRefillKeepsIdle                           |
| 5   | READY       | insertCoin | —             | READY        | readyInsertCoinIsIgnored                      |
| 6   | READY       | ejectCoin  | —             | IDLE         | readyEjectCoinMovesToIdle                     |
| 7   | READY       | turnCrank  | gumballs > 1  | IDLE         | readyTurnCrankWithMultipleGumballsMovesToIdle |
| 8   | READY       | turnCrank  | gumballs == 1 | SOLD_OUT     | readyTurnCrankWithLastGumballMovesToSoldOut   |
| 9   | READY       | refill(n)  | n > 0         | READY        | readyRefillKeepsReady                         |
| 10  | SOLD_OUT    | insertCoin | —             | SOLD_OUT     | soldOutInsertCoinIsIgnored                    |
| 11  | SOLD_OUT    | ejectCoin  | —             | SOLD_OUT     | soldOutEjectCoinIsIgnored                     |
| 12  | SOLD_OUT    | turnCrank  | —             | SOLD_OUT     | soldOutTurnCrankIsIgnored                     |
| 13  | SOLD_OUT    | refill(n)  | n > 0         | IDLE         | soldOutRefillMovesToIdle                      |

**Нэмэлт нөхцөл:** `refill(n <= 0)` нь `false` буцааж, машины төлөв болон бохины тоог өөрчлөхгүй. Үүнийг `refillWithNonPositiveAmountIsRejected()` тестээр шалгасан.

### Тестийн үр дүн

Тест ажиллуулсан команд:

```bash
mvn clean test 2>&1 | tee results/mvn-test-B.txt
```

Үр дүн:

- Нийт ажилласан тест: 14
- Амжилтгүй тест: 0
- Алдаатай тест: 0
- Алгассан тест: 0
- Үр дүн: BUILD SUCCESS

### Тестүүдийн баталж буй зүйл

Эдгээр 14 JUnit тест нь GumballMachine системд тодорхой үйлдлүүд хийгдэх үед төлөв зөв шилжиж байгаа эсэхийг шалгана. Мөн үйлдлийн буцаах утга, бохины үлдэгдэл, зоосны төлөв болон гаргасан бохины тоог шалгасан.

Гэхдээ эдгээр тест нь бүх боломжит үйлдлийн дарааллыг бүрэн шалгахгүй бөгөөд системийн бүх нөхцөл (invariant) үйлдэл бүрийн дараа биелж байгаа эсэхийг батлахгүй. Иймээс бүх тест амжилттай болсон ч системд илрээгүй алдаа үлдэх боломжтой.

## C. Хязгаартай загвар шалгалт (Bounded Model Checking)

### Шалгалтын зорилго

Системийн боломжит үйлдлийн дарааллуудыг автоматаар үүсгэж, тодорхойлсон invariant нөхцөлүүд биелж байгаа эсэхийг шалгасан.

Эхлэх бохины тоо:

- 0
- 1
- 3

Шалгасан үйлдлүүд:

- `insertCoin`
- `ejectCoin`
- `turnCrank`
- `refill(2)`

Үйлдлийн дарааллын урт: 0–5.

### Шалгасан invariant нөхцөлүүд

1. **I1:** `gumballs >= 0` — бохины тоо сөрөг байж болохгүй.
2. **I2:** `(state == SOLD_OUT) == (gumballs == 0)` — бохь дууссан төлөв нь бохины үлдэгдэлтэй нийцсэн байх.
3. **I3:** `hasCoin == (state == READY)` — зоос байгаа эсэх нь READY төлөвтэй нийцсэн байх.

### Загвар шалгалтын үр дүн

Ажиллуулсан команд:

```bash
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
```

Үр дүн:

- Нийт шалгасан дараалал: 4095
- Зөрчилтэй дараалал: 196
- Илэрсэн хамгийн богино эсрэг жишээ: 2 үйлдэл
- Тестийн үр дүн: BUILD FAILURE

### Илэрсэн хамгийн богино эсрэг жишээ

Эхлэх бохины тоо: `1`

Үйлдлийн дараалал:

```text
insertCoin -> turnCrank
```

Эцсийн төлөв:

```text
State: SOLD_OUT
Remaining gumballs: 0
Has coin: true
```

Зөрчигдсөн нөхцөл:

```text
I3: hasCoin == (state == READY)
```

### Алдааны шалтгаан

Машинд нэг ширхэг бохь үлдсэн үед хэрэглэгч зоос хийж, эргүүлэх үйлдэл хийхэд бохь амжилттай гарч, машины төлөв `SOLD_OUT` болж өөрчлөгддөг. Гэвч `turnCrank()` функцийн сүүлчийн бохь гаргах хэсэгт `hasCoin` утгыг `false` болгоогүй тул зоос байгаа гэсэн төлөв буруу хэвээр үлдэж байна.

### B болон C хэсгийн харьцуулалт

B хэсгийн шилжилтэд суурилсан тестүүд тодорхой үйлдэл болон төлөвийн шилжилтүүдийг шалгаж, бүгд амжилттай болсон. Харин C хэсгийн загвар шалгагч олон үйлдлийн дарааллыг автоматаар шалгаснаар B хэсгийн тестүүд илрүүлээгүй `hasCoin` төлөвийн алдааг илрүүлсэн.

## D. Алдааг засах ба Regression Testing

### D1. Алдааг дахин илрүүлэх тест

C хэсгийн загвар шалгалтаар илэрсэн хамгийн богино эсрэг жишээг ашиглан `dispensingLastGumballShouldClearCoinState()` regression тестийг нэмсэн.

Тест нь дараах үйлдлийн дарааллыг шалгана:

1. Машинд нэг ширхэг бохь байна.
2. Хэрэглэгч зоос хийнэ.
3. Хэрэглэгч бариул эргүүлж сүүлчийн бохийг гаргана.
4. Машин `SOLD_OUT` төлөвт шилжиж, `hasCoin` утга `false` болсон байх ёстой.

Эх кодыг засахаас өмнөх үр дүн:

```text
Tests run: 15
Failures: 1
Errors: 0
Skipped: 0
BUILD FAILURE
```

Алдаа нь `hasCoin` утга `true` хэвээр үлдсэнтэй холбоотой байсан.

### D2. Эх кодын засвар

`GumballMachine.java` файлын `turnCrank()` методын сүүлчийн бохийг гаргах хэсэгт `hasCoin = false;` мөрийг нэмсэн.

Засварын өмнө:

```java
} else {
    state = State.SOLD_OUT;
}
```

Засварын дараа:

```java
} else {
    hasCoin = false;
    state = State.SOLD_OUT;
}
```

Ингэснээр сүүлчийн бохийг гаргасны дараа машины төлөв `SOLD_OUT` болж, зоосны төлөв мөн зөв цэвэрлэгдэнэ.

### Regression тестийн засварын дараах үр дүн

Ажиллуулсан команд:

```bash
mvn test -Dtest=GumballMachineTest
```

Үр дүн: `BUILD SUCCESS`

### Загвар шалгагчийн дахин шалгалт

Ажиллуулсан команд:

```bash
mvn test -Dtest=ExplorerTest
```

Үр дүн:

- Нийт шалгасан дараалал: 4095
- Зөрчилтэй дараалал: 0
- Эсрэг жишээ: олдоогүй
- Үр дүн: BUILD SUCCESS

### Бүх тестийн эцсийн үр дүн

Ажиллуулсан команд:

```bash
mvn clean test
```

Үр дүн: BUILD SUCCESS

Regression тестийн өмнөх улаан үр дүн болон засварын дараах ногоон үр дүн нь илэрсэн алдааг зассаныг баталж байна.

Нийт тест: 16
Амжилтгүй тест: 0
Алдаатай тест: 0
Алгассан тест: 0
Үр дүн: BUILD SUCCESS

### Дүгнэлт

Шилжилтэд суурилсан тест нь системийн тодорхой үйлдэл, төлөвийн шилжилтийг шалгахад үр дүнтэй боловч бүх боломжит үйлдлийн дарааллыг шалгаж чаддаггүй. Харин хязгаартай загвар шалгагч нь өгөгдсөн үйлдлүүдийн олон дарааллыг автоматаар үүсгэж, invariant нөхцөлүүдийг шалгах боломж олгодог. Энэ туршилтаар B хэсгийн тестүүдэд илрээгүй `hasCoin` төлөвийн алдаа C хэсэгт илэрсэн. D хэсэгт уг алдааг regression тестээр баталгаажуулж, эх кодыг зассаны дараа бүх шалгалтыг дахин амжилттай ажиллуулсан. Гэхдээ 0–5 гүн хүртэл шалгасан үр дүн нь бүх боломжит дараалалд алдаа байхгүй гэдгийг бүрэн батлахгүй. Илүү том системд TLA+ зэрэг формаль загвар шалгах хэрэгслүүдийг ашиглан төлөвийн олон хувилбар, invariant болон системийн үйл ажиллагааны зөв байдлыг илүү өргөн хүрээнд шинжилж болно.
