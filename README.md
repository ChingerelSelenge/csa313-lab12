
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

| № | Эхлэх төлөв | Үйлдэл | Нөхцөл | Шилжих төлөв | Тестийн метод |
|---|---|---|---|---|---|
| 1 | IDLE | insertCoin | — | READY | idleInsertCoinMovesToReady |
| 2 | IDLE | ejectCoin | — | IDLE | idleEjectCoinIsIgnored |
| 3 | IDLE | turnCrank | — | IDLE | idleTurnCrankIsIgnored |
| 4 | IDLE | refill(n) | n > 0 | IDLE | idleRefillKeepsIdle |
| 5 | READY | insertCoin | — | READY | readyInsertCoinIsIgnored |
| 6 | READY | ejectCoin | — | IDLE | readyEjectCoinMovesToIdle |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | readyTurnCrankWithMultipleGumballsMovesToIdle |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | readyTurnCrankWithLastGumballMovesToSoldOut |
| 9 | READY | refill(n) | n > 0 | READY | readyRefillKeepsReady |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | soldOutInsertCoinIsIgnored |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | soldOutEjectCoinIsIgnored |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | soldOutTurnCrankIsIgnored |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | soldOutRefillMovesToIdle |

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
