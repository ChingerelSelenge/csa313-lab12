## A. FSM загвар

````mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / ignored (false)
    IDLE --> IDLE : turnCrank / ignored (false)
    IDLE --> IDLE : refill(n>0) / gumballs+=n (true)

    READY --> READY : insertCoin / ignored (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs>1] / dispense
    READY --> SOLD_OUT : turnCrank [gumballs==1] / dispense
    READY --> READY : refill(n>0) / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / return coin (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignored (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / ignored (false)
    SOLD_OUT --> IDLE : refill(n>0) / gumballs+=n (true)

## B. Шилжилтэд суурилсан тест

### Шилжилтийн хүснэгт

| № | Эхлэх төлөв | Үйлдэл | Нөхцөл | Шилжих төлөв | Тестийн метод |
|---|---|---|---|---|---|
| 1 | Эхлэл | Constructor | n > 0 | IDLE | idleEjectCoinIsIgnored |
| 2 | Эхлэл | Constructor | n = 0 | SOLD_OUT | soldOutInsertCoinIsIgnored |
| 3 | IDLE | insertCoin | — | READY | idleInsertCoinMovesToReady |
| 4 | IDLE | ejectCoin | — | IDLE | idleEjectCoinIsIgnored |
| 5 | IDLE | turnCrank | — | IDLE | idleTurnCrankIsIgnored |
| 6 | IDLE | refill(n) | n > 0 | IDLE | idleRefillKeepsIdle |
| 7 | READY | insertCoin | — | READY | readyInsertCoinIsIgnored |
| 8 | READY | ejectCoin | — | IDLE | readyEjectCoinMovesToIdle |
| 9 | READY | turnCrank | gumballs > 1 | IDLE | readyTurnCrankWithMultipleGumballsMovesToIdle |
| 10 | READY | turnCrank | gumballs == 1 | SOLD_OUT | readyTurnCrankWithLastGumballMovesToSoldOut |
| 11 | READY | refill(n) | n > 0 | READY | readyRefillKeepsReady |
| 12 | SOLD_OUT | insertCoin | — | SOLD_OUT | soldOutInsertCoinIsIgnored |
| 13 | SOLD_OUT | ejectCoin | — | SOLD_OUT | soldOutEjectCoinIsIgnored |
| 14 | SOLD_OUT | turnCrank | — | SOLD_OUT | soldOutTurnCrankIsIgnored |
| 15 | SOLD_OUT | refill(n) | n > 0 | IDLE | soldOutRefillMovesToIdle |

**Нэмэлт нөхцөл:** `refill(n <= 0)` үйлдэл нь `false` буцааж, машины төлөв болон бохины тоог өөрчлөхгүй. Үүнийг `refillWithNonPositiveAmountIsRejected()` тестээр шалгасан.

### Тестийн үр дүн

Тест ажиллуулсан команд:

```bash
mvn clean test 2>&1 | tee results/mvn-test-B.txt
````

Үр дүн:

- Нийт ажилласан тест: 14
- Амжилтгүй тест: 0
- Алдаатай тест: 0
- Алгассан тест: 0
- Үр дүн: BUILD SUCCESS

### Тестүүдийн баталж буй зүйл

Эдгээр 14 JUnit тест нь GumballMachine системд тодорхой үйлдлүүд хийгдэх үед төлөв зөв шилжиж байгаа эсэхийг шалгана. Мөн үйлдлийн буцаах утга, бохины үлдэгдэл, зоосны төлөв болон гаргасан бохины тоог шалгасан.

Гэхдээ эдгээр тест нь бүх боломжит үйлдлийн дарааллыг бүрэн шалгахгүй бөгөөд системийн бүх нөхцөл (invariant) үйлдэл бүрийн дараа биелж байгаа эсэхийг батлахгүй. Иймээс бүх тест амжилттай болсон ч системд илрээгүй алдаа үлдэх боломжтой.
