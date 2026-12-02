

\# Traveller's Food Box



A WhatsApp-powered AI food ordering assistant for a Bengaluru cloud kitchen.



\*\*Status: Work in progress — not live.\*\*



\## 1. Problem



Travellers passing through Bengaluru railway stations may need convenient access to freshly prepared Kerala and South Indian food.



Traveller's Food Box aims to make advance food ordering easier through a WhatsApp-based conversational assistant.



\## 2. Business concept



Customers place orders through WhatsApp.



The system collects their travel details, validates the order, creates a payment request and confirms the order only after successful payment.



Our own riders hand over the food OUTSIDE the railway stations.



Supported stations:

\- SMVT

\- Banaswadi

\- KR Puram



\## 3. Confirmed business rules



\- Orders are accepted only through WhatsApp.

\- Minimum order value: Rs. 120.

\- Customers may book for today or a future date.

\- Orders close at 12:00 noon IST on the travel date.

\- Station arrival must be at least 80 minutes after order placement.

\- Payment is required before confirmation.

\- Payment links expire after 30 minutes.

\- Kitchen Telegram alerts are sent only for paid orders.

\- No coach or seat details are collected.

\- Refund and cancellation policy is not yet decided.



\## 4. Initial menu



| Item | Price |

|---|---:|

| Chicken Roll | Rs. 120 |

| Chapathi | Rs. 15 |

| Appam | Rs. 15 |

| Ghee Rice | Rs. 60 |

| Veg Curry | Rs. 50 |

| Chicken Curry | Rs. 80 |



\## 5. Planned architecture



Customer

&#x20; -> WhatsApp Business Cloud API

&#x20; -> ElevenLabs conversational agent

&#x20; -> Spring Boot backend

&#x20; -> Order validation and database

&#x20; -> Razorpay payment link

&#x20; -> Verified payment webhook

&#x20; -> Telegram kitchen notification



\## 6. Technology stack



\- Java 21

\- Spring Boot 3

\- Spring Web

\- Spring Validation

\- Spring Data JPA

\- H2 for local development

\- PostgreSQL for production

\- Maven

\- JUnit and MockMvc

\- Bruno API testing

\- Telegram Bot API

\- ElevenLabs Agents

\- WhatsApp Business Cloud API

\- Razorpay Payment Links

\- Docker (later deployment phase)

\- Render or Railway (deployment)



\## 7. Development approach



The backend will be developed and tested locally in development mode first.



No Meta, ElevenLabs or Razorpay integration is required during the initial coding phase.



A simulated payment endpoint will be used to test paid-order behaviour.



Telegram notifications will be tested using real Telegram messages before external payment integrations are introduced.



\## 8. Security



\- Secrets must never be committed.

\- Local environment variables will hold credentials.

\- The repository will remain private during development.

\- Public release will happen only after a secrets review.



\## 9. Project status



Work in progress.


## 10. Development Progress

### Milestone 1 — Development Environment

Status: Completed

- Java 21 installed and verified.
- IntelliJ IDEA installed.
- Git configured.
- Private GitHub repository created.
- Initial project commit pushed.

### Milestone 2 — API Testing and Telegram Setup

Status: Completed

**Bruno**
- Bruno API client installed.
- Travellers Food Box API collection created.
- API requests will be added as backend endpoints are developed.

**Telegram**
- Telegram bot created using BotFather.
- Private kitchen group named TFB Orders created.
- Business owner and kitchen partner added.
- Notification bot added to the group.
- Telegram group Chat ID retrieved.
- Direct Telegram Bot API test successful.
- Test notification received on both phones.

**Important:** Telegram has been tested independently.
Spring Boot integration and automatic paid-order notifications are still pending.

### Next Milestone

Build and test the Spring Boot backend locally, then connect Telegram notifications to successful simulated payments.



## Tests and Verification

### Automated tests

Local Maven test execution:

- Result: BUILD SUCCESS
- Tests run: 11
- Failures: 0
- Errors: 0

### Manual API and workflow verification

| Test | Result |
|---|---|
| GET /health | Successful |
| GET /tools/menu | HTTP 200 OK |
| POST /tools/orders | HTTP 201 Created |
| GET /tools/orders/{id} | HTTP 200 OK |
| Order total calculation | Verified |
| Development payment simulation | Successful |
| Paid order status retrieval | Verified |
| Telegram paid-order notification | Received on both phones |
| Unpaid-order notification suppression | Manually verified |

All tests were performed in the local development environment.

No real customer payments or production WhatsApp integrations have been performed.




