

\# Learning Log



\## Day 1 — 2026-11-30



\### Project setup

\- Started the Traveller's Food Box backend project.

\- Installed Java 21, IntelliJ IDEA and Git.

\- Created a private GitHub repository.



\### What I learned

\- Git tracks local project history.

\- GitHub stores the repository online.



\### Problems encountered

\- To be updated.



\### How I solved them

\- To be updated.



\### Next learning objective

\- Understand the Spring Boot project structure.


## Day 2 — 2026-12-02

### Tools installed
- Installed Bruno API client.
- Created the Travellers Food Box API collection.
- Installed Telegram on mobile.

### Telegram bot setup
- Created a Telegram bot using BotFather.
- Created a private TFB Orders group.
- Added the kitchen partner and notification bot.
- Retrieved the Telegram group Chat ID.

### Practical learning
- Understood how Telegram bots are created and managed.
- Learned that the Telegram Bot API supports HTTP requests.
- Used the getMe endpoint to verify bot authentication.
- Used getUpdates to retrieve group updates and identify the Chat ID.
- Used sendMessage to send a real test notification.
- Verified that both group members received the notification.

### Troubleshooting
- Initially encountered a 404 response while calling getUpdates.
- Resolved the issue and successfully verified the bot connection.

### Results
- Bruno installed and collection created.
- Telegram bot and group successfully configured.
- Test notification delivered to both phones.

### Next learning objective
Understand Spring Boot project structure and build the local backend.


## Milestone — First Menu API

- Started the Spring Boot application successfully.
- Tested GET /health successfully.
- Created the Get Menu request in Bruno.
- Tested GET /tools/menu.
- Received HTTP 200 OK.
- Verified the menu response against the agreed menu prices.

### What I learned
- How Bruno sends HTTP requests.
- How Spring Boot receives GET requests.
- How controllers communicate with services.
- How Java objects are returned as JSON.


## First Working Menu API

- Successfully started the Spring Boot application.
- Verified GET /health.
- Created and tested GET /tools/menu using Bruno.
- Received HTTP 200 OK.
- Verified all five menu items and prices.

### Concepts understood
- @RestController
- @RequestMapping
- @GetMapping
- @Service
- Constructor-based dependency injection
- DTOs and Java records
- BigDecimal for monetary values
- JSON responses


## Milestone — First Simulated Paid Order

- Successfully created a test order using Bruno.
- Verified HTTP 201 Created.
- Confirmed backend price calculation of Rs. 120.
- Retrieved the saved order using its generated UUID.
- Configured Telegram environment variables in IntelliJ.
- Successfully simulated a payment in development mode.
- Verified the Telegram notification was delivered to both phones.

### Technical concepts learned
- REST POST and GET requests.
- Order persistence using Spring Data JPA and H2.
- Payment status transitions.
- Environment variables in IntelliJ.
- Calling the Telegram Bot API from Java.
- Triggering notifications after payment success.

### Remaining verification
- Verify paid status through order retrieval.
- Verify unpaid orders do not generate alerts.
- Run the complete automated test suite.



## Milestone — Payment and Telegram Integration

### Completed
- Created a test order using Bruno.
- Verified the order was saved in H2.
- Simulated successful payment through the development endpoint.
- Confirmed the order status changed to PAID.
- Retrieved the paid order successfully.
- Received a real Telegram kitchen notification on both phones.
- Created a separate unpaid test order.
- Verified that the unpaid order did not trigger a Telegram alert.

### What I learned
- Payment status transitions.
- Development-mode payment simulation.
- Integration of Spring Boot with the Telegram Bot API.
- Environment variable configuration in IntelliJ.
- Why kitchen notifications must depend on verified payment success.

### Next objective
- Complete automated tests.
- Review the project.
- Prepare the first development milestone release.



## 2026-12-02 — Local Backend Testing Milestone

### Automated testing
- Executed the Maven test lifecycle.
- Tests run: 11.
- Failures: 0.
- Errors: 0.
- Build result: BUILD SUCCESS.

### End-to-end manual testing
- Started Spring Boot successfully.
- Verified the health endpoint.
- Retrieved all five menu items through Bruno.
- Created a test food order.
- Verified the calculated order total.
- Retrieved the order using its UUID.
- Simulated successful payment.
- Verified the order status changed to PAID.
- Received Telegram kitchen notifications on both phones.
- Created a separate unpaid order.
- Verified that the unpaid order did not trigger a Telegram notification.

### What I learned
- Maven compilation and automated testing.
- REST API testing with Bruno.
- Controller, service and repository interaction.
- H2 database persistence during application runtime.
- Payment status transitions.
- Spring Boot integration with Telegram.

### Next objective
Review the backend implementation, improve test coverage and prepare the v0.1 milestone release.




