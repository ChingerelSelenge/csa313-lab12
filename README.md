## A. FSM загвар

```mermaid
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